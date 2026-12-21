package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.Chamber;
import com.cvezga.winecooler.enums.Status;

public interface WineCooler {

    Status getWinCoolerStatus();

    Double getTemperature(ChamberService.CHAMBER chamber);

    Status getChamberStatus(ChamberService.CHAMBER chamber);

    boolean turnOnLight(ChamberService.CHAMBER chamber);

    boolean turnOffLight(ChamberService.CHAMBER chamber);

    Status getLightStatus(ChamberService.CHAMBER chamber);

    boolean turnOnInternalFan(ChamberService.CHAMBER chamber);

    boolean turnOffInternalFan(ChamberService.CHAMBER chamber);

    Status getInternalFantStatus(ChamberService.CHAMBER chamber);

    boolean turnOnExternalFan(ChamberService.CHAMBER chamber);

    boolean turnOffExternalFan(ChamberService.CHAMBER chamber);

    Status getExternalFantStatus(ChamberService.CHAMBER chamber);

    boolean turnOnPeltier(ChamberService.CHAMBER chamber);

    boolean turnOffPeltier(ChamberService.CHAMBER chamber);

    Status getPeltierStatus(ChamberService.CHAMBER chamber);


}
