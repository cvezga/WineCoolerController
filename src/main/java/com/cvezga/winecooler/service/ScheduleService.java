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


    /**
     * Runs the cooler control cycle every 500 ms while the cooler is on; while off, requests
     * all GPIO outputs to turn off.
     */
    @Scheduled(fixedRate = 500)
    public void checkChamberTemperature() {
        if (this.winCoolerService.getWinCoolerStatus() == OnOffState.ON) {
            winCoolerService.checkTemperature();
        } else if (this.winCoolerService.getWinCoolerStatus() == OnOffState.OFF) {
            winCoolerService.turnOff();
        }
    }
}
