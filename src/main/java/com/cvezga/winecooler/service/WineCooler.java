package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.Chamber;
import com.cvezga.winecooler.enums.Status;

public interface WineCooler {

    Status getWinCoolerStatus();

    Double getTemperature(Chamber.ChamberLocation chamberLocation);

    Status getChamberStatus(Chamber.ChamberLocation chamberLocation);

    boolean turnOnLight(Chamber.ChamberLocation  chamberLocation);

    boolean turnOffLight(Chamber.ChamberLocation  chamberLocation);

    Status getLightStatus(Chamber.ChamberLocation  chamberLocation);

    boolean turnOnInternalFan(Chamber.ChamberLocation  chamberLocation);

    boolean turnOffInternalFan(Chamber.ChamberLocation  chamberLocation);

    Status getInternalFantStatus(Chamber.ChamberLocation  chamberLocation);

    boolean turnOnExternalFan(Chamber.ChamberLocation  chamberLocation);

    boolean turnOffExternalFan(Chamber.ChamberLocation  chamberLocation);

    Status getExternalFantStatus(Chamber.ChamberLocation  chamberLocation);

    boolean turnOnPeltier(Chamber.ChamberLocation  chamberLocation);

    boolean turnOffPeltier(Chamber.ChamberLocation  chamberLocation);

    Status getPeltierStatus(Chamber.ChamberLocation  chamberLocation);

    void checkTemperature(Chamber.ChamberLocation  chamberLocation);
}
