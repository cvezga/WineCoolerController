package com.cvezga.winecooler.service;

import com.cvezga.winecooler.enums.ChamberLocation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

public interface TemperatureReader {


    /**
     * Reads sensor values and updates the current readings used by chamber control.
     *
     * @throws Exception if a sensor reading cannot be completed
     */
    void readTemperature() throws Exception;

    /**
     * Returns the temperature adjusted by the configured sensor offset.
     *
     * @param sensorLocation chamber whose sensor is queried
     * @return adjusted temperature in degrees Celsius
     */
    Double getTemperature(ChamberLocation sensorLocation);

    /**
     * Returns the measured temperature before applying the configured sensor offset.
     *
     * @param sensorLocation chamber whose sensor is queried
     * @return raw temperature in degrees Celsius
     */
    Double getRawTemperature(ChamberLocation sensorLocation);

    static class Sensor {
        private final String sensorId;
        private final double offset;
        private double temperature;

        Sensor(String sensorId, double offset, double temperature) {
            this.sensorId = sensorId;
            this.offset = offset;
            this.temperature = temperature;
        }

        /**
         * Applies the sensor's configured offset to its stored reading.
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
     void controlTemperature() {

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