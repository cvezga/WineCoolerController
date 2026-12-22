package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.enums.OnOffState;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.core.config.Scheduled;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Slf4j
@Service
@ConditionalOnProperty(
        name = "winecooler.gpio.mode",
        havingValue = "emulated",
        matchIfMissing = true
)
public class EmulatedTemperatureReader implements TemperatureReader {

    private static final long CHART_INTERVAL = 5 * 60_000;

    @Value("${temp.upper.sensor.id:28-000000232521}")
    private String upperSensorId;
    @Value("${temp.upper.sensor.offset:0}")
    private double upperSensorOffset;
    @Value("${temp.lower.sensor.id:28-000000227c74}")
    private String lowerSensorId;
    @Value("${temp.lower.sensor.offset:0.625}")
    private double lowerSensorOffset;

    private List<Path> sensors;

    private Map<String, Sensor> temperatureMap;

    private Double currentTemp = 26.0;
    private Double tempDelta = 0.05;

    private final ChamberState upperChamber;
    private final ChamberState lowerChamber;
    private final ChartService chartService;
    private Long lastChartTimestamp;

    public EmulatedTemperatureReader(@Qualifier("upperChamber") ChamberState upperChamber,
                                     @Qualifier("lowerChamber") ChamberState lowerChamber,
                                     ChartService chartService) {
        this.upperChamber = upperChamber;
        this.lowerChamber = lowerChamber;
        this.chartService = chartService;

        try {
            sensors = findSensors();
        } catch (IOException e) {
            sensors = null;
            log.warn("No Sensor device reading detected");
        }
    }

    /**
     * Creates the emulated sensor entries and initializes both chamber readings to 32 degrees.
     *
     * @return sensor states keyed by configured sensor identifier
     */
    private Map<String, Sensor> initTemperatureMap() {
        Map<String, Sensor> temperatureMap = new HashMap<>();

        //upper sensor
        temperatureMap.put(upperSensorId, new Sensor(upperSensorId, upperSensorOffset, 32));
        //lower sensor
        temperatureMap.put(lowerSensorId, new Sensor(lowerSensorId, lowerSensorOffset, 32));

        this.upperChamber.setTemperature(32.0);
        this.lowerChamber.setTemperature(32.0);

        return temperatureMap;
    }

    //@Scheduled(fixedRate = 60_000)
    /**
     * Advances simulated chamber temperatures according to Peltier state, updates the emulated
     * sensor values, and records chart data no more often than once every five minutes.
     *
     * @throws Exception retained by the reader interface; this implementation does not read hardware
     */
    public void readTemperature() throws Exception {

        if (temperatureMap == null) {
            temperatureMap = initTemperatureMap();
        }

        if (sensors != null && !sensors.isEmpty()) {
            for (Path sensor : sensors) {

                ChamberState chamberState = getChamber(sensor);
                if(chamberState.getPeltierStatus() == OnOffState.ON && this.currentTemp > 0){
                    Double temperature = chamberState.getTemperature();
                    if(temperature !=null) {
                        temperature -= this.tempDelta;
                        chamberState.setTemperature(temperature);
                    }
                }else
                if(chamberState.getPeltierStatus() == OnOffState.OFF && this.currentTemp < 32
                ){
                    Double temperature = chamberState.getTemperature();
                    if(temperature !=null) {
                        temperature += this.tempDelta;
                        chamberState.setTemperature(temperature);
                    }
                }

                String sensorId = sensor.toString().split("/")[5].trim();
                log.info("Temperature path: {} sensor_id:{} -> {} °C ({} °F)", sensor.toAbsolutePath(), sensorId, chamberState.getTemperature(), chamberState.getTemperature() * 9 / 5 + 32);
                Sensor sensorObj = temperatureMap.get(sensorId);
                //log.info(temperatureMap.keySet());
                if (sensorObj != null) {
                    sensorObj.temperature = chamberState.getTemperature();
                    //log.info("Temperature {}: {} °C ({} °F)", sensorId, sensorObj.getTemperature(), sensorObj.getTemperature() * 9 / 5 + 32);
                } else {
                    log.error("Sensor Id {} not found int sensor temperature map.", sensorId);
                }


            }

        } else {
            log.warn("No Sensor device reading detected");
        }

        recordTemperaturesIfDue();

        double temp1 = getRawTemperature(ChamberLocation.UPPER);
        double temp2 = getRawTemperature(ChamberLocation.LOWER);
        double tempAdj1 = getTemperature(ChamberLocation.UPPER);
        double tempAdj2 = getTemperature(ChamberLocation.LOWER);
//        this.upperChamber.setTemperature(tempAdj1);
//        this.lowerChamber.setTemperature(tempAdj2);
        log.info("Temp Diff Raw:{} , Adjusted:{}", (temp1 - temp2), (tempAdj1 - tempAdj2));
    }

    /**
     * Persists non-null chamber readings when the five-minute chart interval has elapsed.
     */
    private void recordTemperaturesIfDue() {
        long now = System.currentTimeMillis();
        if (lastChartTimestamp != null && now - lastChartTimestamp < CHART_INTERVAL) {
            return;
        }

        boolean recorded = false;
        if (upperChamber.getTemperature() != null) {
            chartService.addTemperatureEntry(ChamberLocation.UPPER, upperChamber.getTemperature());
            recorded = true;
        }
        if (lowerChamber.getTemperature() != null) {
            chartService.addTemperatureEntry(ChamberLocation.LOWER, lowerChamber.getTemperature());
            recorded = true;
        }
        if (recorded) {
            lastChartTimestamp = now;
        }
    }

    /**
     * Matches a simulated sensor path to its chamber using the configured sensor identifiers.
     *
     * @param sensor sensor path to resolve
     * @return matching chamber, or {@code null} if the path matches neither configured sensor
     */
    private ChamberState getChamber(Path sensor) {
        if(sensor.toString().contains(upperSensorId))
            return this.upperChamber;
        if(sensor.toString().contains(lowerSensorId))
            return this.lowerChamber;
        return null;
    }

    /**
     * Returns the two fixed pseudo-paths used by the emulated sensor loop.
     *
     * @return simulated upper and lower sensor paths
     * @throws IOException declared for compatibility with sensor discovery in the real reader
     */
    private List<Path> findSensors() throws IOException {
        List<Path> list = new ArrayList<>();
        list.add(Path.of("0/1/2/3/4/28-000000232521"));
        list.add(Path.of("0/1/2/3/4/28-000000227c74"));
        return list;
    }

    /**
     * Returns the simulated sensor reading with its configured offset applied.
     *
     * @param sensorLocation chamber whose sensor is queried
     * @return adjusted temperature in degrees Celsius
     */
    public Double getTemperature(ChamberLocation sensorLocation) {
        String sensorId = sensorLocation == ChamberLocation.UPPER ? upperSensorId : lowerSensorId;
        return temperatureMap.get(sensorId).getTemperature();
    }

    /**
     * Returns the simulated sensor reading before its configured offset is applied.
     *
     * @param sensorLocation chamber whose sensor is queried
     * @return raw temperature in degrees Celsius
     */
    public Double getRawTemperature(ChamberLocation sensorLocation) {
        String sensorId = sensorLocation == ChamberLocation.UPPER ? upperSensorId : lowerSensorId;
        return temperatureMap.get(sensorId).temperature;
    }

    private static class Sensor {
        private final String sensorId;
        private final double offset;
        private double temperature;

        public Sensor(String sensorId, double offset, double temperature) {
            this.sensorId = sensorId;
            this.offset = offset;
            this.temperature = temperature;
        }

        /**
         * Applies the configured offset to the sensor's stored reading.
         *
         * @return adjusted temperature
         */
        double getTemperature() {
            return temperature + offset;
        }
    }


}