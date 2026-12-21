package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.ChamberState;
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

    private ChamberState upperChamberState;
    private ChamberState lowerChamberState;
    private OnOffState winCoolerStatus;

    public WineCoolerService(
            @Qualifier("upperChamber") ChamberState upperChamber,
            @Qualifier("lowerChamber") ChamberState lowerChamber) {

        this.winCoolerStatus = OnOffState.OFF;

        this.upperChamberState = upperChamber;
        this.lowerChamberState = lowerChamber;

    }


    public OnOffState getWinCoolerStatus() {
        return this.winCoolerStatus;
    }


    public Double getTemperature(ChamberState.ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getTemperature();
    }


    public OnOffState getChamberStatus(ChamberState.ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getStatus();
    }


    public boolean turnOnLight(ChamberState.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setLightStatus(OnOffState.ON);
        return true;
    }


    public boolean turnOffLight(ChamberState.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setLightStatus(OnOffState.OFF);
        return true;
    }


    public OnOffState getLightStatus(ChamberState.ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getLightStatus();
    }


    public boolean turnOnInternalFan(ChamberState.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setInternalFanStatus(OnOffState.ON);
        return true;
    }


    public boolean turnOffInternalFan(ChamberState.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setInternalFanStatus(OnOffState.OFF);
        return true;
    }


    public OnOffState getInternalFantStatus(ChamberState.ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getInternalFanStatus();
    }


    public boolean turnOnExternalFan(ChamberState.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setExternalFanStatus(OnOffState.ON);
        return true;
    }


    public boolean turnOffExternalFan(ChamberState.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setExternalFanStatus(OnOffState.OFF);
        return true;
    }


    public OnOffState getExternalFantStatus(ChamberState.ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getExternalFanStatus();
    }


    public boolean turnOnPeltier(ChamberState.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setPeltierStatus(OnOffState.ON);
        return true;
    }


    public boolean turnOffPeltier(ChamberState.ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setPeltierStatus(OnOffState.OFF);
        return true;
    }


    public OnOffState getPeltierStatus(ChamberState.ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getPeltierStatus();
    }


    public void checkTemperature(ChamberState.ChamberLocation chamberLocation) {

    }

    private ChamberState getChamber(ChamberState.ChamberLocation chamberLocation) {
        switch (chamberLocation) {
            case UPPER:
                return upperChamberState;
            case LOWER:
                return lowerChamberState;
            default:
                throw new RuntimeException("Chamber not supported: " + chamberLocation);
        }
    }

    public void setState(OnOffState newState) {
        if (this.winCoolerStatus != newState) {
            this.winCoolerStatus = newState;
            log.info("Wincoller state set to " + newState);
        } else {
            log.info("Wincoller already " + newState);
        }
    }
}
