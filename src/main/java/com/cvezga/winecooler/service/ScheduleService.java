package com.cvezga.winecooler.service;


import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.enums.OnOffState;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ScheduleService {


    private final TemperatureReader temperatureReader;
    private final ChamberService chamberService;

    private WineCoolerService winCoolerService;

    public ScheduleService(TemperatureReader temperatureReader,
                           ChamberService chamberService,
                           WineCoolerService winCoolerService) {
        this.temperatureReader = temperatureReader;
        this.chamberService = chamberService;
        this.winCoolerService = winCoolerService;
    }


    @Scheduled(fixedRate = 250)
    public void checkChamberTemperature() {
        //if (this.winCoolerService.getWinCoolerStatus() == OnOffState.ON) {
            //Double upperTemp = temperatureReader.getTemperature("upper");
            //Double lowerTemp = temperatureReader.getTemperature("lower");
            winCoolerService.checkTemperature(ChamberLocation.UPPER);
            winCoolerService.checkTemperature(ChamberLocation.LOWER);
        //}
    }
}
