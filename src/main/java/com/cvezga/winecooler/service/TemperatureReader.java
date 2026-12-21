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


    void readTemperature() throws Exception;

    Double getTemperature(ChamberLocation sensorLocation);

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