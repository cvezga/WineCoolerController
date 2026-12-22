package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Slf4j
@Service
@ConditionalOnProperty(
        name = "winecooler.gpio.mode",
        havingValue = "real"
)
public class RealTemperatureReader implements TemperatureReader {

    private static final long LOG_INTERVAL = 5 * 60_000;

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

    private final ChamberState upperChamber;
    private final ChamberState lowerChamber;

    private final ChartService chartService;

    private Long lastLogTimestamp;
    private Long lastChartTimestamp;


    public RealTemperatureReader(@Qualifier("upperChamber") ChamberState upperChamber,
                                 @Qualifier("lowerChamber") ChamberState lowerChamber, ChartService chartService) {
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
     * Creates one zero-initialized sensor reading for each configured chamber sensor.
     *
     * @return sensor states keyed by configured sensor identifier
     */
    private Map<String, Sensor> initTemperatureMap() {
        Map<String, Sensor> temperatureMap = new HashMap<>();

        //upper sensor
        temperatureMap.put(upperSensorId, new Sensor(upperSensorId, upperSensorOffset, 0));
        //lower sensor
        temperatureMap.put(lowerSensorId, new Sensor(lowerSensorId, lowerSensorOffset, 0));

        return temperatureMap;
    }

    //@Scheduled(fixedRate = 60_000)
    /**
     * Reads discovered 1-Wire sensor files, accepts CRC-valid readings, updates chamber state,
     * and records chart data at most once per five-minute interval.
     * Unconfigured sensors are ignored and per-file I/O errors are logged.
     *
     * @throws Exception if a non-I/O error prevents the reading cycle from completing
     */
    public void readTemperature() throws Exception {

        if (lastLogTimestamp == null) {
            lastLogTimestamp = System.currentTimeMillis();
        }

        if (temperatureMap == null) {
            temperatureMap = initTemperatureMap();
        }

        long now = System.currentTimeMillis();
        boolean shouldRecordChart = lastChartTimestamp == null || now - lastChartTimestamp >= LOG_INTERVAL;
        boolean chartRecorded = false;

        if (sensors != null && !sensors.isEmpty()) {
            for (Path sensor : sensors) {
                try {

                    ChamberState chamber = getChamber(sensor);
                    if (chamber == null) {
                        log.warn("Ignoring unconfigured temperature sensor: {}", sensor);
                        continue;
                    }

                    String data = Files.readString(sensor);
                    String[] lines = data.split("\\R");

                    if (lines.length >= 2 && lines[0].endsWith("YES")) {
                        int index = lines[1].lastIndexOf("t=");
                        if (index >= 0) {
                            double celsius = Long.parseLong(
                                    lines[1].substring(index + 2).trim()
                            ) / 1000.0;

                            chamber.setTemperature(celsius);
                            if (shouldRecordChart) {
                                chartService.addTemperatureEntry(chamber.getChamberLocation(), chamber.getTemperature());
                                chartRecorded = true;
                            }

                            String sensorId = sensor.toString().split("/")[5].trim();
                            if (System.currentTimeMillis() - lastLogTimestamp > LOG_INTERVAL) {
                                log.info("Temperature path: {} sensor_id:{} -> {} °C ({} °F)", sensor.toAbsolutePath(), sensorId, celsius, celsius * 9 / 5 + 32);
                            }
                            Sensor sensorObj = temperatureMap.get(sensorId);
                            //log.info(temperatureMap.keySet());
                            if (sensorObj != null) {
                                sensorObj.temperature = celsius;
                                //log.info("Temperature {}: {} °C ({} °F)", sensorId, sensorObj.getTemperature(), sensorObj.getTemperature() * 9 / 5 + 32);
                            } else {
                                log.error("Sensor Id {} not found int sensor temperature map.", sensorId);
                            }
                        }
                    } else {
                        log.error("Sensor reading failed CRC validation");
                    }
                } catch (IOException e) {
                    log.error("Unable to read temperature: " + e.getMessage());
                }
            }

        } else {
            log.warn("No Sensor device reading detected");
        }

        if (chartRecorded) {
            lastChartTimestamp = now;
        }

        double temp1 = getRawTemperature(ChamberLocation.UPPER);
        double temp2 = getRawTemperature(ChamberLocation.LOWER);
        double tempAdj1 = getTemperature(ChamberLocation.UPPER);
        double tempAdj2 = getTemperature(ChamberLocation.LOWER);
        this.upperChamber.setTemperature(temp1);
        this.lowerChamber.setTemperature(temp2);
        if (System.currentTimeMillis() - lastLogTimestamp > LOG_INTERVAL) {
            log.info("Temp Diff Raw:{} , Adjusted:{}", (temp1 - temp2), (tempAdj1 - tempAdj2));
            lastLogTimestamp = System.currentTimeMillis();
        }
    }

    /**
     * Discovers 1-Wire devices with the standard {@code 28-} prefix under the system device path.
     *
     * @return discovered {@code w1_slave} files
     * @throws IOException if the device directory cannot be listed
     */
    private List<Path> findSensors() throws IOException {
        try (Stream<Path> paths = Files.list(
                Path.of("/sys/bus/w1/devices"))) {
            return paths.filter(p -> p.getFileName().toString().startsWith("28-"))
                    .map(p -> p.resolve("w1_slave")).toList();
        }
    }

    /**
     * Returns the latest sensor reading with its configured offset applied.
     *
     * @param sensorLocation chamber whose sensor is queried
     * @return adjusted temperature in degrees Celsius
     */
    public Double getTemperature(ChamberLocation sensorLocation) {
        String sensorId = sensorLocation == ChamberLocation.UPPER ? upperSensorId : lowerSensorId;
        return temperatureMap.get(sensorId).getTemperature();
    }

    /**
     * Returns the latest sensor reading before its configured offset is applied.
     *
     * @param sensorLocation chamber whose sensor is queried
     * @return raw temperature in degrees Celsius
     */
    public Double getRawTemperature(ChamberLocation sensorLocation) {
        String sensorId = sensorLocation == ChamberLocation.UPPER ? upperSensorId : lowerSensorId;
        return temperatureMap.get(sensorId).temperature;
    }

    /**
     * Resolves a discovered sensor file to a chamber by its configured sensor identifier.
     *
     * @param sensor sensor file path to resolve
     * @return matching chamber, or {@code null} if the sensor is not configured
     */
    private ChamberState getChamber(Path sensor) {
        if (sensor.toString().contains(upperSensorId))
            return this.upperChamber;
        if (sensor.toString().contains(lowerSensorId))
            return this.lowerChamber;
        return null;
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
         * Applies the configured calibration offset to the stored raw reading.
         *
         * @return adjusted temperature
         */
        double getTemperature() {
            return temperature + offset;
        }
    }

    /**
     * sample method
     *
     @Scheduled(fixedDelay = 5000)
     public void controlTemperature() {

     double temperature = temperatureService
     .getCurrentTemperature();

     if (temperature >= 13.0 && !peltierService.isOn()) {
     peltierService.turnOn();
     }

     if (temperature <= 11.0 && peltierService.isOn()) {
     peltierService.turnOff();
     }
     }**/
}