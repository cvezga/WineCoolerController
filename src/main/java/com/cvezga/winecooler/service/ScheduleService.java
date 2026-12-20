package com.cvezga.winecooler.service;


import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ScheduleService {

    private final TemperatureReader temperatureReader;
    private final ChamberService chamberService;

    public ScheduleService(TemperatureReader temperatureReader, ChamberService chamberService) {
        this.temperatureReader = temperatureReader;
        this.chamberService = chamberService;
    }


    @Scheduled(fixedRate = 250)
    public void checkChamberTemperature(){
        Double upperTemp = temperatureReader.getTemperature("upper");
        Double lowerTemp = temperatureReader.getTemperature("lower");
        chamberService.checkTemperature(ChamberService.CHAMBER.UPPER, upperTemp);
        chamberService.checkTemperature(ChamberService.CHAMBER.LOWER, lowerTemp);

    }
}
