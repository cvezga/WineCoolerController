package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.Chamber;
import com.cvezga.winecooler.enums.Status;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EmulatorService implements WineCooler {

    //lower chamber
    @Value("${upper_chamber_relay.light:26}")
    private int upperChamberRelayLight;
    @Value("${upper_chamber_relay.external_fan:5}")
    private int upperChamberRelayExternalFan;
    @Value("${upper_chamber_relay.internal_fan:6}")
    private int upperChamberRelayInternalFan;
    @Value("${upper_chamber_relay.peltier:13}")
    private int upperChamberRelayPeltier;

    //Lower chamber
    @Value("${lower_chamber_relay.light:26}")
    private int lowerChamberRelayLight;
    @Value("${lower_chamber_relay.external_fan:5}")
    private int lowerChamberRelayExternalFan;
    @Value("${lower_chamber_relay.internal_fan:6}")
    private int lowerChamberRelayInternalFan;
    @Value("${lower_chamber_relay.peltier:13}")
    private int lowerChamberRelayPeltier;

    private Chamber upperChamber;
    private Chamber lowerChamber;
    private Status winCoolerStatus;

    public EmulatorService() {

        this.winCoolerStatus = Status.OFF;

        this.upperChamber = new Chamber("Upper Chamber Emulated", Status.OFF,
                upperChamberRelayLight,
                upperChamberRelayInternalFan,
                upperChamberRelayExternalFan,
                upperChamberRelayPeltier
        );

        this.lowerChamber = new Chamber("Lower Chamber Emulated", Status.OFF,
                lowerChamberRelayLight,
                lowerChamberRelayInternalFan,
                lowerChamberRelayExternalFan,
                lowerChamberRelayPeltier
        );

    }

    @Override
    public Status getWinCoolerStatus() {
        return this.winCoolerStatus;
    }

    @Override
    public Double getTemperature(ChamberService.CHAMBER chamber) {
        return getChamber(chamber).getTemperature();
    }

    @Override
    public Status getChamberStatus(ChamberService.CHAMBER chamber) {
        return getChamber(chamber).getStatus();
    }

    @Override
    public boolean turnOnLight(ChamberService.CHAMBER chamber) {
        getChamber(chamber).setLightStatus(Status.ON);
        return true;
    }

    @Override
    public boolean turnOffLight(ChamberService.CHAMBER chamber) {
        getChamber(chamber).setLightStatus(Status.OFF);
        return true;
    }

    @Override
    public Status getLightStatus(ChamberService.CHAMBER chamber) {
        return getChamber(chamber).getLightStatus();
    }

    @Override
    public boolean turnOnInternalFan(ChamberService.CHAMBER chamber) {
        getChamber(chamber).setInternalFanStatus(Status.ON);
        return true;
    }

    @Override
    public boolean turnOffInternalFan(ChamberService.CHAMBER chamber) {
        getChamber(chamber).setInternalFanStatus(Status.OFF);
        return true;
    }

    @Override
    public Status getInternalFantStatus(ChamberService.CHAMBER chamber) {
        return getChamber(chamber).getInternalFanStatus();
    }

    @Override
    public boolean turnOnExternalFan(ChamberService.CHAMBER chamber) {
        getChamber(chamber).setExternalFanStatus(Status.ON);
        return true;
    }

    @Override
    public boolean turnOffExternalFan(ChamberService.CHAMBER chamber) {
        getChamber(chamber).setExternalFanStatus(Status.OFF);
        return true;
    }

    @Override
    public Status getExternalFantStatus(ChamberService.CHAMBER chamber) {
        return getChamber(chamber).getExternalFanStatus();
    }

    @Override
    public boolean turnOnPeltier(ChamberService.CHAMBER chamber) {
        getChamber(chamber).setPeltierStatus(Status.ON);
        return true;
    }

    @Override
    public boolean turnOffPeltier(ChamberService.CHAMBER chamber) {
        getChamber(chamber).setPeltierStatus(Status.OFF);
        return true;
    }

    @Override
    public Status getPeltierStatus(ChamberService.CHAMBER chamber) {
        return getChamber(chamber).getPeltierStatus();
    }

    private Chamber getChamber(ChamberService.CHAMBER chamber) {
        switch (chamber) {
            case UPPER:
                return upperChamber;
            case LOWER:
                return lowerChamber;
            default:
                throw new RuntimeException("Chamber not supported: " + chamber);
        }
    }
}
