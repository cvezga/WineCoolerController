package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.Chamber;

public interface WineCooler {

    Chamber.Status getWinCoolerStatus();

    Double getTemperature(ChamberService.CHAMBER chamber);

    Chamber.Status getChamberStatus(ChamberService.CHAMBER chamber);

    boolean turnOnLight(ChamberService.CHAMBER chamber);

    boolean turnOffLight(ChamberService.CHAMBER chamber);

    Chamber.Status getLightStatus(ChamberService.CHAMBER chamber);

    boolean turnOnInternalFan(ChamberService.CHAMBER chamber);

    boolean turnOffInternalFan(ChamberService.CHAMBER chamber);

    Chamber.Status getInternalFantStatus(ChamberService.CHAMBER chamber);

    boolean turnOnExternalFan(ChamberService.CHAMBER chamber);

    boolean turnOffExternalFan(ChamberService.CHAMBER chamber);

    Chamber.Status getExternalFantStatus(ChamberService.CHAMBER chamber);

    boolean turnOnPeltier(ChamberService.CHAMBER chamber);

    boolean turnOffPeltier(ChamberService.CHAMBER chamber);

    Chamber.Status getPeltierStatus(ChamberService.CHAMBER chamber);


}
