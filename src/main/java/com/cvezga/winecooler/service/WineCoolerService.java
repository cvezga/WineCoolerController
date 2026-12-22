package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.enums.OnOffState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class WineCoolerService {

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

    private final TemperatureReader temperatureReader;

    private final ChamberState upperChamberState;
    private final ChamberState lowerChamberState;

    private final ChamberService chamberService;
    private OnOffState winCoolerStatus;

    private final GpioService gpioService;

    public WineCoolerService(
            TemperatureReader temperatureReader,
            ChamberService chamberService,
            @Qualifier("upperChamber") ChamberState upperChamber,
            @Qualifier("lowerChamber") ChamberState lowerChamber, GpioService gpioService) {

        this.temperatureReader = temperatureReader;
        this.chamberService = chamberService;
        this.gpioService = gpioService;

        this.winCoolerStatus = OnOffState.ON;
        upperChamber.setStatus(OnOffState.ON);
        lowerChamber.setStatus(OnOffState.ON);

        this.upperChamberState = upperChamber;
        this.lowerChamberState = lowerChamber;

    }


    public OnOffState getWinCoolerStatus() {
        return this.winCoolerStatus;
    }


    public Double getTemperature(ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getTemperature();
    }


    public OnOffState getChamberStatus(ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getStatus();
    }


    public boolean turnOnLight(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setLightStatus(OnOffState.ON);
        return true;
    }


    public boolean turnOffLight(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setLightStatus(OnOffState.OFF);
        return true;
    }


    public OnOffState getLightStatus(ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getLightStatus();
    }


    public boolean turnOnInternalFan(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setInternalFanStatus(OnOffState.ON);
        return true;
    }


    public boolean turnOffInternalFan(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setInternalFanStatus(OnOffState.OFF);
        return true;
    }


    public OnOffState getInternalFantStatus(ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getInternalFanStatus();
    }


    public boolean turnOnExternalFan(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setExternalFanStatus(OnOffState.ON);
        return true;
    }


    public boolean turnOffExternalFan(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setExternalFanStatus(OnOffState.OFF);
        return true;
    }


    public OnOffState getExternalFantStatus(ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getExternalFanStatus();
    }


    public boolean turnOnPeltier(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setPeltierStatus(OnOffState.ON);
        return true;
    }


    public boolean turnOffPeltier(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setPeltierStatus(OnOffState.OFF);
        return true;
    }


    public OnOffState getPeltierStatus(ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getPeltierStatus();
    }


    public void checkTemperature()
    {
        try {
            this.temperatureReader.readTemperature();
            checkChamberTemperature(ChamberLocation.UPPER);
            checkChamberTemperature(ChamberLocation.LOWER);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

    }

    private void checkChamberTemperature(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        if(!chamberState.isShutdown()) {
            Double temp = chamberState.getTemperature();
            if (temp != null && temp > chamberState.getMaxTemperature()) {
                this.chamberService.turnOnChamber(chamberLocation);
            } else if (temp != null && temp < chamberState.getMinTemperature()) {
                this.chamberService.turnOffChamber(chamberLocation);
            }
        }
    }

    private ChamberState getChamber(ChamberLocation chamberLocation) {
        return switch (chamberLocation) {
            case UPPER -> upperChamberState;
            case LOWER -> lowerChamberState;
            default -> throw new RuntimeException("Chamber not supported: " + chamberLocation);
        };
    }

    public void setState(OnOffState newState) {
        if (this.winCoolerStatus != newState) {
            this.winCoolerStatus = newState;
            log.info("Winecooler state set to " + newState);
        } else {
            log.info("Winecooler already " + newState);
        }
    }

    public void turnOff() {
        gpioService.turnAllOff();
    }
}
