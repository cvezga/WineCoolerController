package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.Chamber;
import com.cvezga.winecooler.dto.Device;
import com.cvezga.winecooler.enums.Status;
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

    private final Chamber upperChamber;
    private final Chamber lowerChamber;

    private final GpioService gpioService;

    public ChamberService(GpioService gpioService) {
        this.gpioService = gpioService;
        this.upperChamber = new Chamber("Upper Chamber",
                Status.OFF,
                upperChamberRelayLight,
                upperChamberRelayExternalFan,
                upperChamberRelayInternalFan,
                upperChamberRelayPeltier);
        this.lowerChamber = new Chamber("Lower Chamber",
                Status.OFF,
                lowerChamberRelayLight,
                lowerChamberRelayExternalFan,
                lowerChamberRelayInternalFan,
                lowerChamberRelayPeltier);
    }


    public void checkTemperature(Chamber chamber) {
        if (chamber.getStatus() == Status.ON) {
            if (chamber.getTemperature() >= chamber.getMaxTemperature()) {
                turnOnPeltier(chamber);
            } else if (chamber.getTemperature()  <= chamber.getMinTemperature()) {
                turnOffPeltier(chamber);
            }
        }
    }

    public boolean turnOnLight(Chamber.ChamberLocation chamberLocation) {
        Chamber chamber = getChamber(chamberLocation);
        int relay = chamber.getLightRelay();
        return turnOn(relay);
    }

    public boolean turnOnLight(Chamber chamber) {
        int relay = chamber.getLightRelay();
        return turnOn(relay);
    }

    public boolean turnOffLight(Chamber.ChamberLocation chamberLocation) {
        Chamber chamber = getChamber(chamberLocation);
        int relay = chamber.getLightRelay();
        return turnOff(relay);
    }

    public boolean turnOffLight(Chamber chamber) {
        int relay = chamber.getLightRelay();
        return turnOff(relay);
    }

    public boolean turnOnExternalFan(Chamber chamber) {
        int relay = chamber.getExternalFanRelay();
        return turnOn(relay);
    }

    public boolean turnOffExternalFan(Chamber chamber) {
        int relay = chamber.getExternalFanRelay();
        return turnOff(relay);
    }

    public boolean turnOnInternalFan(Chamber chamber) {
        int relay = chamber.getInternalFanRelay();
        return turnOn(relay);
    }

    public boolean turnOffInternalFan(Chamber chamber) {
        int relay = chamber.getInternalFanRelay();
        return turnOff(relay);
    }

    public boolean turnOnPeltier(Chamber chamber) {
        int relay = chamber.getPeltierRelay();
        return turnOn(relay);
    }

    public boolean turnOffPeltier(Chamber chamber) {
        int relay = chamber.getPeltierRelay();
        return turnOff(relay);
    }


    private boolean turnOn(int relay) {
        return gpioService.turnOn(relay);
    }

    private boolean turnOff(int relay) {
        return gpioService.turnOff(relay);
    }

    private Chamber getChamber(Chamber.ChamberLocation chamberLocation) {
        switch (chamberLocation) {
            case UPPER:
                return upperChamber;
            case LOWER:
                return lowerChamber;
            default:
                throw new RuntimeException("Chamber not supported: " + chamberLocation);
        }
    }

}
