package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.enums.OnOffState;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ChamberService {

    //Upper chamber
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

    private final ChamberState upperChamberState;
    private final ChamberState lowerChamberState;

    private final GpioService gpioService;

    public ChamberService(GpioService gpioService,
                          @Qualifier("upperChamber") ChamberState upperChamber,
                          @Qualifier("lowerChamber") ChamberState lowerChamber) {
        this.gpioService = gpioService;
        this.upperChamberState = upperChamber;
        this.lowerChamberState = lowerChamber;
    }


    public void checkTemperature(ChamberState chamberState) {
        if (chamberState.getStatus() == OnOffState.ON) {
            if (chamberState.getTemperature() >= chamberState.getMaxTemperature()) {
                turnOnPeltier(chamberState);
            } else if (chamberState.getTemperature()  <= chamberState.getMinTemperature()) {
                turnOffPeltier(chamberState);
            }
        }
    }

    public boolean turnOnLight(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        int relay = chamberState.getLightRelay();
        return turnOn(relay);
    }

    public boolean turnOnLight(ChamberState chamberState) {
        int relay = chamberState.getLightRelay();
        return turnOn(relay);
    }

    public boolean turnOffLight(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        int relay = chamberState.getLightRelay();
        return turnOff(relay);
    }

    public boolean turnOffLight(ChamberState chamberState) {
        int relay = chamberState.getLightRelay();
        return turnOff(relay);
    }

    public boolean turnOnExternalFan(ChamberState chamberState) {
        int relay = chamberState.getExternalFanRelay();
        return turnOn(relay);
    }

    public boolean turnOffExternalFan(ChamberState chamberState) {
        int relay = chamberState.getExternalFanRelay();
        return turnOff(relay);
    }

    public boolean turnOnInternalFan(ChamberState chamberState) {
        int relay = chamberState.getInternalFanRelay();
        return turnOn(relay);
    }

    public boolean turnOffInternalFan(ChamberState chamberState) {
        int relay = chamberState.getInternalFanRelay();
        return turnOff(relay);
    }

    public boolean turnOnPeltier(ChamberState chamberState) {
        int relay = chamberState.getPeltierRelay();
        return turnOn(relay);
    }

    public boolean turnOffPeltier(ChamberState chamberState) {
        int relay = chamberState.getPeltierRelay();
        return turnOff(relay);
    }


    private boolean turnOn(int relay) {
        return gpioService.turnOn(relay);
    }

    private boolean turnOff(int relay) {
        return gpioService.turnOff(relay);
    }

    private ChamberState getChamber(ChamberLocation chamberLocation) {
        switch (chamberLocation) {
            case UPPER:
                return upperChamberState;
            case LOWER:
                return lowerChamberState;
            default:
                throw new RuntimeException("Chamber not supported: " + chamberLocation);
        }
    }

}
