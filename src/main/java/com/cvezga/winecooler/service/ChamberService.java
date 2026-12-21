package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.Chamber;
import com.cvezga.winecooler.dto.Device;
import com.cvezga.winecooler.enums.Status;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ChamberService {

    public enum CHAMBER {UPPER, LOWER}

    ;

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


    public void checkTemperature(CHAMBER chamberId, Double temperature) {
        Chamber chamber = getChamber(chamberId);
        if (chamber.getStatus() == Status.ON) {
            if (temperature >= chamber.getMaxTemperature()) {
                turnOnPeltier(chamberId);
            } else if (temperature <= chamber.getMinTemperature()) {
                turnOffPeltier(chamberId);
            }
        }
    }

    public boolean turnOnLight(CHAMBER chamber) {
        int relay = getChamber(chamber).getLightRelay();
        return turnOn(relay);
    }

    public boolean turnOffLight(CHAMBER chamber) {
        int relay = getChamber(chamber).getLightRelay();
        return turnOff(relay);
    }

    public boolean turnOnExternalFan(CHAMBER chamber) {
        int relay = getChamber(chamber).getExternalFanRelay();
        return turnOn(relay);
    }

    public boolean turnOffExternalFan(CHAMBER chamber) {
        int relay = getChamber(chamber).getExternalFanRelay();
        return turnOff(relay);
    }

    public boolean turnOnInternalFan(CHAMBER chamber) {
        int relay = getChamber(chamber).getInternalFanRelay();
        return turnOn(relay);
    }

    public boolean turnOffInternalFan(CHAMBER chamber) {
        int relay = getChamber(chamber).getInternalFanRelay();
        return turnOff(relay);
    }

    public boolean turnOnPeltier(CHAMBER chamber) {
        int relay = getChamber(chamber).getPeltierRelay();
        return turnOn(relay);
    }

    public boolean turnOffPeltier(CHAMBER chamber) {
        int relay = getChamber(chamber).getPeltierRelay();
        return turnOff(relay);
    }


    private boolean turnOn(int relay) {
        return gpioService.turnOn(relay);
    }

    private boolean turnOff(int relay) {
        return gpioService.turnOff(relay);
    }

    private Chamber getChamber(CHAMBER chamber) {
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
