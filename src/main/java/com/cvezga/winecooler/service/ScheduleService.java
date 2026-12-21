package com.cvezga.winecooler.service;


import com.cvezga.winecooler.dto.Chamber;
import com.cvezga.winecooler.enums.Status;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ScheduleService {

    private boolean runModeEmulated;

    private final TemperatureReader temperatureReader;
    private final ChamberService chamberService;

    private WineCooler winCoolerService;

    public ScheduleService(@Value("${run.mode.emulated:true}") boolean runModeEmulated,
                           TemperatureReader temperatureReader,
                           ChamberService chamberService, EmulatorService emulatorService,
                           WinCoolerService winCoolerService) {
        this.runModeEmulated = runModeEmulated;
        this.temperatureReader = temperatureReader;
        this.chamberService = chamberService;
        if (runModeEmulated) {
            this.winCoolerService = emulatorService;
        } else {
            this.winCoolerService = winCoolerService;
        }
    }


    @Scheduled(fixedRate = 250)
    public void checkChamberTemperature() {
        if (this.winCoolerService.getWinCoolerStatus() == Status.ON) {
            //Double upperTemp = temperatureReader.getTemperature("upper");
            //Double lowerTemp = temperatureReader.getTemperature("lower");
            winCoolerService.checkTemperature(Chamber.ChamberLocation.UPPER);
            winCoolerService.checkTemperature(Chamber.ChamberLocation.LOWER);
        }
    }
}
