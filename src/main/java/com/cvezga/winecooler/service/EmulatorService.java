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

    private final ChamberService chamberService;

    private Chamber upperChamber;
    private Chamber lowerChamber;
    private Status winCoolerStatus;
    private int upperChamberTemperatureDelta;
    private int lowerChamberTemperatureDelta;

    private double temperatureDelta;

    public EmulatorService(ChamberService chamberService) {
        this.chamberService = chamberService;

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

        init();

    }

    private void init() {
        this.upperChamberTemperatureDelta = 0;
        this.lowerChamberTemperatureDelta = 0;
        this.upperChamber.setTemperature(26.0);
        this.lowerChamber.setTemperature(26.0);
        temperatureDelta = 0.01;
    }

    @Override
    public Status getWinCoolerStatus() {
        return this.winCoolerStatus;
    }

    @Override
    public Double getTemperature(Chamber.ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getTemperature();
    }

    @Override
    public Status getChamberStatus(Chamber.ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getStatus();
    }

    @Override
    public boolean turnOnLight(Chamber.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setLightStatus(Status.ON);
        return true;
    }

    @Override
    public boolean turnOffLight(Chamber.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setLightStatus(Status.OFF);
        return true;
    }

    @Override
    public Status getLightStatus(Chamber.ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getLightStatus();
    }

    @Override
    public boolean turnOnInternalFan(Chamber.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setInternalFanStatus(Status.ON);
        return true;
    }

    @Override
    public boolean turnOffInternalFan(Chamber.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setInternalFanStatus(Status.OFF);
        return true;
    }

    @Override
    public Status getInternalFantStatus(Chamber.ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getInternalFanStatus();
    }

    @Override
    public boolean turnOnExternalFan(Chamber.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setExternalFanStatus(Status.ON);
        return true;
    }

    @Override
    public boolean turnOffExternalFan(Chamber.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setExternalFanStatus(Status.OFF);
        return true;
    }

    @Override
    public Status getExternalFantStatus(Chamber.ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getExternalFanStatus();
    }

    @Override
    public boolean turnOnPeltier(Chamber.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setPeltierStatus(Status.ON);
        return true;
    }

    @Override
    public boolean turnOffPeltier(Chamber.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setPeltierStatus(Status.OFF);
        return true;
    }

    @Override
    public Status getPeltierStatus(Chamber.ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getPeltierStatus();
    }

    @Override
    public void checkTemperature(Chamber.ChamberLocation chamberLocation) {
        Chamber chamber = getChamber(chamberLocation);
        updateTemperature(chamber);
        this.chamberService.checkTemperature(chamber);

    }

    private void updateTemperature(Chamber chamber) {
        if (chamber.getStatus() == Status.ON) {
            double temp = chamber.getTemperature();
            switch (chamber.getChamberLocation()) {
                case UPPER -> {
                    if (upperChamberTemperatureDelta == 0 && chamber.getStatus() == Status.ON) {
                        upperChamberTemperatureDelta = -1;
                    } else {
                        upperChamberTemperatureDelta = 1;
                    }
                    temp += temperatureDelta * upperChamberTemperatureDelta;

                }
                case LOWER -> {
                    if (lowerChamberTemperatureDelta == 0 && chamber.getStatus() == Status.ON) {
                        lowerChamberTemperatureDelta = -1;
                    } else {
                        lowerChamberTemperatureDelta = 1;
                    }
                    temp += temperatureDelta * lowerChamberTemperatureDelta;
                }
            }

            if (temp > 0 && temp < 40) {
                chamber.setTemperature(temp);
            }

        }
    }

    private Chamber getChamber(Chamber.ChamberLocation chamberLocation) {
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
