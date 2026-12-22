package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.enums.OnOffState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Slf4j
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
            } else if (chamberState.getTemperature() <= chamberState.getMinTemperature()) {
                turnOffPeltier(chamberState);
            }
        }
    }

    public boolean turnOnLight(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        int relay = chamberState.getLightRelay();
        boolean b = turnOn(relay);
        chamberState.setLightStatus(OnOffState.ON);
        gpioService.turnOn(chamberState.getLightRelay());
        return b;
    }

    public boolean turnOnLight(ChamberState chamberState) {
        int relay = chamberState.getLightRelay();
        boolean b = turnOn(relay);
        chamberState.setLightStatus(OnOffState.ON);
        return b;
    }

    public boolean turnOffLight(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        int relay = chamberState.getLightRelay();
        boolean b = turnOn(relay);
        chamberState.setLightStatus(OnOffState.OFF);
        gpioService.turnOff(chamberState.getLightRelay());
        return b;
    }

    public boolean turnOffLight(ChamberState chamberState) {
        int relay = chamberState.getLightRelay();
        boolean b = turnOn(relay);
        chamberState.setLightStatus(OnOffState.OFF);
        return b;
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

    /**
     * When chamber is turned on the following devices should turn on:
     * - Internal Fan
     * - External Fan
     * - Peltier
     *
     * @param chamberLocation
     * @return
     */
    public boolean turnOnChamber(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        if (!chamberState.isShutdown()) {
            int internalFanRelay = chamberState.getInternalFanRelay();
            int externalFanRelay = chamberState.getExternalFanRelay();
            int peltierRelay = chamberState.getPeltierRelay();
            boolean b0 = this.gpioService.turnOn(internalFanRelay);
            boolean b1 = this.gpioService.turnOn(externalFanRelay);
            boolean b2 = this.gpioService.turnOn(peltierRelay);
            chamberState.setInternalFanStatus(OnOffState.ON);
            chamberState.setExternalFanStatus(OnOffState.ON);
            chamberState.setPeltierStatus(OnOffState.ON);
            return b0 && b1 && b2;
        }
        return false;
    }

    /**
     * When chamber is turned off the following devices states should apply:
     * - Internal Fan: Keep on
     * - External Fan: Keep on for configured timeout
     * - Peltier: turn off
     *
     * @param chamberLocation
     * @return
     */
    public boolean turnOffChamber(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        int peltierRelay = chamberState.getPeltierRelay();
        chamberState.setPeltierTurnOffTimestamp(System.currentTimeMillis());

        boolean b2 = this.gpioService.turnOff(peltierRelay);
        chamberState.setInternalFanStatus(OnOffState.ON);
        chamberState.setExternalFanStatus(OnOffState.ON);
        chamberState.setPeltierStatus(OnOffState.OFF);


        return b2;
    }

    @Scheduled(fixedRate = 250)
    public void checkFanTimeout() {
        checkFanTimeout(ChamberLocation.UPPER);
        checkFanTimeout(ChamberLocation.LOWER);
    }

    public void checkFanTimeout(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        Long peltierTurnOffTimestamp = chamberState.getPeltierTurnOffTimestamp();
        if (peltierTurnOffTimestamp != null && System.currentTimeMillis() > peltierTurnOffTimestamp + chamberState.getPeltierTurnOffTimeout()) {
            this.gpioService.turnOff(chamberState.getPeltierRelay());
            this.gpioService.turnOff(chamberState.getInternalFanRelay());
            this.gpioService.turnOff(chamberState.getExternalFanRelay());
            chamberState.setPeltierStatus(OnOffState.OFF);
            chamberState.setInternalFanStatus(OnOffState.OFF);
            chamberState.setExternalFanStatus(OnOffState.OFF);
            chamberState.setPeltierTurnOffTimestamp(null);
            log.info("External and internal fan turned off for {}", chamberState.getName());
        }
    }

    public boolean shutdownChamberTrue(ChamberLocation chamberLocation) {
        turnOffChamber(chamberLocation);
        ChamberState chamberState = getChamber(chamberLocation);
        chamberState.setShutdown(true);
        return true;
    }

    public boolean shutdownChamberFalse(ChamberLocation chamberLocation) {
        turnOnChamber(chamberLocation);
        ChamberState chamberState = getChamber(chamberLocation);
        chamberState.setShutdown(false);
        return false;
    }

    public boolean chamberTemperatureUp(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        Double temperatureDefault = chamberState.getTemperatureDefault();
        Double minTemperature = chamberState.getMinTemperature();
        Double maxTemperature = chamberState.getMaxTemperature();
        chamberState.setTemperatureDefault(temperatureDefault + 1);
        chamberState.setMaxTemperature(maxTemperature + 1);
        chamberState.setMinTemperature(minTemperature + 1);
        return true;
    }

    public boolean chamberTemperatureDown(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        Double temperatureDefault = chamberState.getTemperatureDefault();
        Double minTemperature = chamberState.getMinTemperature();
        Double maxTemperature = chamberState.getMaxTemperature();
        chamberState.setTemperatureDefault(temperatureDefault - 1);
        chamberState.setMaxTemperature(maxTemperature - 1);
        chamberState.setMinTemperature(minTemperature - 1);
        return true;
    }
}
