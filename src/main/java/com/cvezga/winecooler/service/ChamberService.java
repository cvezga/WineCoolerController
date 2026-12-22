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

    @Value("${temp.temperature.min:6}")
    private Double temperatureMinimum;
    @Value("${temp.temperature.max:19}")
    private Double temperatureMaximum;

    private final ChamberState upperChamberState;
    private final ChamberState lowerChamberState;

    private final GpioService gpioService;
    private final TemperatureSetpointStore setpointStore;

    public ChamberService(GpioService gpioService,
                          @Qualifier("upperChamber") ChamberState upperChamber,
                          @Qualifier("lowerChamber") ChamberState lowerChamber,
                          TemperatureSetpointStore setpointStore) {
        this.gpioService = gpioService;
        this.upperChamberState = upperChamber;
        this.lowerChamberState = lowerChamber;
        this.setpointStore = setpointStore;
    }


    /**
     * Applies the chamber's configured hysteresis to its current temperature while it is on.
     * The Peltier is enabled at or above the maximum and disabled at or below the minimum.
     *
     * @param chamberState chamber whose temperature and thresholds determine Peltier control
     */
    public void checkTemperature(ChamberState chamberState) {
        if (chamberState.getStatus() == OnOffState.ON) {
            if (chamberState.getTemperature() >= chamberState.getMaxTemperature()) {
                turnOnPeltier(chamberState);
            } else if (chamberState.getTemperature() <= chamberState.getMinTemperature()) {
                turnOffPeltier(chamberState);
            }
        }
    }

    /**
     * Turns on the selected chamber's light relay and records its logical light state.
     *
     * @param chamberLocation chamber whose light should be activated
     * @return the result of the relay activation
     */
    public boolean turnOnLight(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        int relay = chamberState.getLightRelay();
        boolean b = turnOn(relay);
        chamberState.setLightStatus(OnOffState.ON);
        gpioService.turnOn(chamberState.getLightRelay());
        return b;
    }

    /**
     * Turns on the supplied chamber's light relay and records its logical light state.
     *
     * @param chamberState chamber whose light should be activated
     * @return the result of the relay activation
     */
    public boolean turnOnLight(ChamberState chamberState) {
        int relay = chamberState.getLightRelay();
        boolean b = turnOn(relay);
        chamberState.setLightStatus(OnOffState.ON);
        return b;
    }

    /**
     * Requests the selected chamber's light to turn off and records its logical state as off.
     *
     * @param chamberLocation chamber whose light should be deactivated
     * @return the result returned by the initial relay-on request
     */
    public boolean turnOffLight(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        int relay = chamberState.getLightRelay();
        boolean b = turnOn(relay);
        chamberState.setLightStatus(OnOffState.OFF);
        gpioService.turnOff(chamberState.getLightRelay());
        return b;
    }

    /**
     * Records the supplied chamber's light as off; the current implementation calls the
     * relay-on helper before updating the logical state.
     *
     * @param chamberState chamber whose logical light state is changed
     * @return the result of the relay-on request
     */
    public boolean turnOffLight(ChamberState chamberState) {
        int relay = chamberState.getLightRelay();
        boolean b = turnOn(relay);
        chamberState.setLightStatus(OnOffState.OFF);
        return b;
    }

    /**
     * Activates the supplied chamber's external fan relay.
     *
     * @param chamberState chamber whose external fan should be activated
     * @return the relay service result
     */
    public boolean turnOnExternalFan(ChamberState chamberState) {
        int relay = chamberState.getExternalFanRelay();
        return turnOn(relay);
    }

    /**
     * Deactivates the supplied chamber's external fan relay.
     *
     * @param chamberState chamber whose external fan should be deactivated
     * @return the relay service result
     */
    public boolean turnOffExternalFan(ChamberState chamberState) {
        int relay = chamberState.getExternalFanRelay();
        return turnOff(relay);
    }

    /**
     * Activates the supplied chamber's internal fan relay.
     *
     * @param chamberState chamber whose internal fan should be activated
     * @return the relay service result
     */
    public boolean turnOnInternalFan(ChamberState chamberState) {
        int relay = chamberState.getInternalFanRelay();
        return turnOn(relay);
    }

    /**
     * Deactivates the supplied chamber's internal fan relay.
     *
     * @param chamberState chamber whose internal fan should be deactivated
     * @return the relay service result
     */
    public boolean turnOffInternalFan(ChamberState chamberState) {
        int relay = chamberState.getInternalFanRelay();
        return turnOff(relay);
    }

    /**
     * Activates the supplied chamber's Peltier relay.
     *
     * @param chamberState chamber whose Peltier should be activated
     * @return the relay service result
     */
    public boolean turnOnPeltier(ChamberState chamberState) {
        int relay = chamberState.getPeltierRelay();
        return turnOn(relay);
    }

    /**
     * Deactivates the supplied chamber's Peltier relay.
     *
     * @param chamberState chamber whose Peltier should be deactivated
     * @return the relay service result
     */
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

    /**
     * Resolves a configured chamber state from its location.
     *
     * @param chamberLocation chamber location to resolve
     * @return the matching chamber state
     * @throws RuntimeException if the location is unsupported
     */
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

    public Double getTemperatureMinimum() {
        return temperatureMinimum;
    }

    public Double getTemperatureMaximum() {
        return temperatureMaximum;
    }

    /**
     * Turns on the chamber's internal fan, external fan, and Peltier unless it is shut down.
     * Logical component states are set to on when activation is attempted.
     *
     * @param chamberLocation chamber to activate
     * @return {@code false} if the chamber is shut down; otherwise true only if all relays report on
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
     * Turns off the chamber's Peltier, leaves both fans marked on, and starts the configured
     * fan cooldown timer.
     *
     * @param chamberLocation chamber to cool down
     * @return the Peltier relay deactivation result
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

    /**
     * Checks both chambers and turns off their Peltier and fan relays once each cooldown expires.
     */
    @Scheduled(fixedRate = 250)
    public void checkFanTimeout() {
        checkFanTimeout(ChamberLocation.UPPER);
        checkFanTimeout(ChamberLocation.LOWER);
    }

    /**
     * Turns off the selected chamber's Peltier and fans after its recorded cooldown has elapsed.
     * The pending timestamp is cleared when the timeout is processed.
     *
     * @param chamberLocation chamber whose cooldown should be checked
     */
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

    /**
     * Starts the chamber's cooldown and marks it shut down so normal activation is prevented.
     *
     * @param chamberLocation chamber to shut down
     * @return always {@code true} after the shutdown flag is set
     */
    public boolean shutdownChamberTrue(ChamberLocation chamberLocation) {
        turnOffChamber(chamberLocation);
        ChamberState chamberState = getChamber(chamberLocation);
        chamberState.setShutdown(true);
        return true;
    }

    /**
     * Requests chamber activation and clears its shutdown flag.
     *
     * @param chamberLocation chamber to resume
     * @return always {@code false} in the current implementation
     */
    public boolean shutdownChamberFalse(ChamberLocation chamberLocation) {
        turnOnChamber(chamberLocation);
        ChamberState chamberState = getChamber(chamberLocation);
        chamberState.setShutdown(false);
        return false;
    }

    /**
     * Raises the chamber's default target and both hysteresis thresholds by one degree,
     * bounded by the configured global minimum and maximum.
     *
     * @param chamberLocation chamber whose target should be raised
     * @return {@code true} if the target changed, otherwise {@code false} when no increase is possible
     */
    public synchronized boolean chamberTemperatureUp(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        Double temperatureDefault = chamberState.getTemperatureDefault();
        double newTemperatureDefault = Math.max(temperatureMinimum, Math.min(temperatureMaximum, temperatureDefault + 1));
        if (newTemperatureDefault <= temperatureDefault) {
            return false;
        }

        double adjustment = newTemperatureDefault - temperatureDefault;
        setpointStore.saveTemperatureDefault(chamberLocation, newTemperatureDefault);
        chamberState.setTemperatureDefault(newTemperatureDefault);
        chamberState.setMaxTemperature(chamberState.getMaxTemperature() + adjustment);
        chamberState.setMinTemperature(chamberState.getMinTemperature() + adjustment);
        return true;
    }

    /**
     * Lowers the chamber's default target and both hysteresis thresholds by one degree,
     * bounded by the configured global minimum and maximum.
     *
     * @param chamberLocation chamber whose target should be lowered
     * @return {@code true} if the target changed, otherwise {@code false} when no decrease is possible
     */
    public synchronized boolean chamberTemperatureDown(ChamberLocation chamberLocation) {
        ChamberState chamberState = getChamber(chamberLocation);
        Double temperatureDefault = chamberState.getTemperatureDefault();
        double newTemperatureDefault = Math.max(temperatureMinimum, Math.min(temperatureMaximum, temperatureDefault - 1));
        if (newTemperatureDefault >= temperatureDefault) {
            return false;
        }

        double adjustment = newTemperatureDefault - temperatureDefault;
        setpointStore.saveTemperatureDefault(chamberLocation, newTemperatureDefault);
        chamberState.setTemperatureDefault(newTemperatureDefault);
        chamberState.setMaxTemperature(chamberState.getMaxTemperature() + adjustment);
        chamberState.setMinTemperature(chamberState.getMinTemperature() + adjustment);
        return true;
    }
}
