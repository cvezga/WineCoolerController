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


    /**
     * Returns the current temperature stored for the selected chamber.
     *
     * @param chamberLocation chamber to inspect
     * @return current chamber temperature, or {@code null} if no reading is available
     */
    public Double getTemperature(ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getTemperature();
    }


    /**
     * Returns the logical on/off status of the selected chamber.
     *
     * @param chamberLocation chamber to inspect
     * @return chamber state
     */
    public OnOffState getChamberStatus(ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getStatus();
    }


    /**
     * Marks the selected chamber's light state as on without changing a GPIO relay.
     *
     * @param chamberLocation chamber whose light state should be updated
     * @return always {@code true}
     */
    public boolean turnOnLight(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setLightStatus(OnOffState.ON);
        return true;
    }


    /**
     * Marks the selected chamber's light state as off without changing a GPIO relay.
     *
     * @param chamberLocation chamber whose light state should be updated
     * @return always {@code true}
     */
    public boolean turnOffLight(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setLightStatus(OnOffState.OFF);
        return true;
    }


    /**
     * Returns the selected chamber's logical light state.
     *
     * @param chamberLocation chamber to inspect
     * @return light state
     */
    public OnOffState getLightStatus(ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getLightStatus();
    }


    /**
     * Marks the selected chamber's internal fan state as on without changing a GPIO relay.
     *
     * @param chamberLocation chamber whose fan state should be updated
     * @return always {@code true}
     */
    public boolean turnOnInternalFan(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setInternalFanStatus(OnOffState.ON);
        return true;
    }


    /**
     * Marks the selected chamber's internal fan state as off without changing a GPIO relay.
     *
     * @param chamberLocation chamber whose fan state should be updated
     * @return always {@code true}
     */
    public boolean turnOffInternalFan(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setInternalFanStatus(OnOffState.OFF);
        return true;
    }


    /**
     * Returns the selected chamber's logical internal fan state.
     *
     * @param chamberLocation chamber to inspect
     * @return internal fan state
     */
    public OnOffState getInternalFantStatus(ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getInternalFanStatus();
    }


    /**
     * Marks the selected chamber's external fan state as on without changing a GPIO relay.
     *
     * @param chamberLocation chamber whose fan state should be updated
     * @return always {@code true}
     */
    public boolean turnOnExternalFan(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setExternalFanStatus(OnOffState.ON);
        return true;
    }


    /**
     * Marks the selected chamber's external fan state as off without changing a GPIO relay.
     *
     * @param chamberLocation chamber whose fan state should be updated
     * @return always {@code true}
     */
    public boolean turnOffExternalFan(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setExternalFanStatus(OnOffState.OFF);
        return true;
    }


    /**
     * Returns the selected chamber's logical external fan state.
     *
     * @param chamberLocation chamber to inspect
     * @return external fan state
     */
    public OnOffState getExternalFantStatus(ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getExternalFanStatus();
    }


    /**
     * Marks the selected chamber's Peltier state as on without changing a GPIO relay.
     *
     * @param chamberLocation chamber whose Peltier state should be updated
     * @return always {@code true}
     */
    public boolean turnOnPeltier(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setPeltierStatus(OnOffState.ON);
        return true;
    }


    /**
     * Marks the selected chamber's Peltier state as off without changing a GPIO relay.
     *
     * @param chamberLocation chamber whose Peltier state should be updated
     * @return always {@code true}
     */
    public boolean turnOffPeltier(ChamberLocation chamberLocation) {
        getChamber(chamberLocation).setPeltierStatus(OnOffState.OFF);
        return true;
    }


    /**
     * Returns the selected chamber's logical Peltier state.
     *
     * @param chamberLocation chamber to inspect
     * @return Peltier state
     */
    public OnOffState getPeltierStatus(ChamberLocation chamberLocation) {
        return getChamber(chamberLocation).getPeltierStatus();
    }


    /**
     * Reads both sensors and requests cooling when a non-null chamber reading is above its
     * maximum or stops cooling when below its minimum, unless that chamber is shut down.
     * Reader failures are wrapped in {@link RuntimeException}.
     *
     * @throws RuntimeException if the temperature reader fails
     */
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

    /**
     * Applies the strict greater-than/less-than temperature bounds for one non-shutdown chamber.
     *
     * @param chamberLocation chamber whose temperature should be evaluated
     */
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

    /**
     * Resolves the state object for a configured chamber location.
     *
     * @param chamberLocation chamber location to resolve
     * @return matching chamber state
     * @throws RuntimeException if the location is unsupported
     */
    private ChamberState getChamber(ChamberLocation chamberLocation) {
        return switch (chamberLocation) {
            case UPPER -> upperChamberState;
            case LOWER -> lowerChamberState;
            default -> throw new RuntimeException("Chamber not supported: " + chamberLocation);
        };
    }

    /**
     * Updates and logs the cooler's logical state; this does not itself switch GPIO outputs.
     *
     * @param newState state to record
     */
    public void setState(OnOffState newState) {
        if (this.winCoolerStatus != newState) {
            this.winCoolerStatus = newState;
            log.info("Winecooler state set to " + newState);
        } else {
            log.info("Winecooler already " + newState);
        }
    }

    /**
     * Requests that the GPIO service turn off every configured output.
     */
    public void turnOff() {
        gpioService.turnAllOff();
    }
}
