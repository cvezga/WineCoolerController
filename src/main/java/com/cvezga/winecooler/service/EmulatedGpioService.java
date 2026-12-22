
package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.ChamberState;
import com.pi4j.Pi4J;
import com.pi4j.context.Context;
import com.pi4j.io.gpio.digital.DigitalOutput;
import com.pi4j.io.gpio.digital.DigitalState;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@ConditionalOnProperty(
        name = "winecooler.gpio.mode",
        havingValue = "emulated",
        matchIfMissing = true
)
public class EmulatedGpioService implements GpioService {


    // Logical relay status: true = ON, false = OFF
    private final Set<Integer> pinSet = new HashSet<>();
    private final Map<Integer, Boolean> relayStatus = new LinkedHashMap<>();
    private final ChamberState upperChamber;
    private final ChamberState lowerChamber;

    public EmulatedGpioService(@Qualifier("upperChamber") ChamberState upperChamber,
                               @Qualifier("lowerChamber") ChamberState lowerChamber) {
        this.upperChamber = upperChamber;
        this.lowerChamber = lowerChamber;
    }

    /**
     * Initializes every chamber relay as logically off and rejects duplicate GPIO assignments.
     *
     * @throws RuntimeException if a GPIO pin is assigned more than once
     */
    @PostConstruct
    public void initialize() {


        for (int gpioPin : upperChamber.getRelayGpios()) {
            if (!pinSet.contains(gpioPin)) {
                relayStatus.put(gpioPin, false);
                pinSet.add(gpioPin);
            } else {
                throw new RuntimeException("GPIO " + gpioPin + " already assigned!");
            }
        }
        for (int gpioPin : lowerChamber.getRelayGpios()) {
            if (!pinSet.contains(gpioPin)) {
                relayStatus.put(gpioPin, false);
                pinSet.add(gpioPin);
            } else {
                throw new RuntimeException("GPIO " + gpioPin + " already assigned!");
            }
        }


        log.info("Initialized {} GPIO relays", relayStatus.size());
    }

    /**
     * Marks a configured relay as on in the emulated state map.
     *
     * @param relayNumber relay identifier
     * @return resulting logical state; an unknown relay causes a {@link NullPointerException}
     */
    public boolean turnOn(int relayNumber) {
        if (!relayStatus.get(relayNumber)) {
            relayStatus.put(relayNumber, true);
            log.info("Relay " + relayNumber + " ON");
        }
        return relayStatus.get(relayNumber);
    }

    /**
     * Marks a configured relay as off in the emulated state map.
     *
     * @param relayNumber relay identifier
     * @return resulting logical state; an unknown relay causes a {@link NullPointerException}
     */
    public boolean turnOff(int relayNumber) {
        if (relayStatus.get(relayNumber)) {
            Boolean put = relayStatus.put(relayNumber, false);
            log.info("Relay " + relayNumber + " OFF");
        }

        return relayStatus.get(relayNumber);
    }

    /**
     * Does not change relay state; the all-on operation is currently unimplemented here.
     */
    public void turnAllOn() {
        //relays.keySet().forEach(this::turnOn);
    }

    /**
     * Does not change relay state; the all-off operation is currently unimplemented here.
     */
    public void turnAllOff() {
        //relays.keySet().forEach(this::turnOff);
    }

    /**
     * Reads the emulated state of one configured relay.
     *
     * @param relayNumber relay identifier
     * @return {@code true} when on, otherwise {@code false}; an unknown relay causes a
     *         {@link NullPointerException}
     */
    public boolean getStatus(int relayNumber) {
        return relayStatus.get(relayNumber);
    }

    /**
     * Returns a mutable snapshot of the emulated relay states.
     *
     * @return a copy of the relay-state map
     */
    public Map<Integer, Boolean> getAllStatus() {
        return new LinkedHashMap<>(relayStatus);
    }


    /**
     * Performs no cleanup because the emulated implementation owns no hardware resources.
     */
    @PreDestroy
    public void shutdown() {


    }
}
