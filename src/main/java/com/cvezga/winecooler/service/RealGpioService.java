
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

import java.util.*;

@Slf4j
@Service
@ConditionalOnProperty(
        name = "winecooler.gpio.mode",
        havingValue = "real"
)
public class RealGpioService implements GpioService {

    List<Integer> pins = new ArrayList<>();
    private Context pi4j;

    private final Map<Integer, DigitalOutput> relays = new LinkedHashMap<>();

    // Logical relay status: true = ON, false = OFF
    private final Map<Integer, Boolean> relayStatus = new LinkedHashMap<>();


    public RealGpioService(@Qualifier("upperChamber") ChamberState upperChamber,
                           @Qualifier("lowerChamber") ChamberState lowerChamber) {



        pins.addAll(upperChamber.getRelayGpios());
        pins.addAll(lowerChamber.getRelayGpios());

        Set<Integer> checkDupPins = new HashSet<>(pins);
        if (checkDupPins.size() != pins.size()) {
            throw new RuntimeException("The are duplicated gpoi assigned!");
        }



    }


    /**
     * Creates the Pi4J context and configures each assigned relay as an inactive output.
     */
    @PostConstruct
    public void initialize() {

        pi4j = Pi4J.newAutoContext();

        for (int gpioPin : pins) {

            DigitalOutput output = pi4j.create(
                    DigitalOutput.newConfigBuilder(pi4j)
                            .id("relay-" + gpioPin)
                            .name("Wine Cooler Relay " + gpioPin)
                            .bcm(gpioPin)
                            .initial(DigitalState.HIGH)
                            .shutdown(DigitalState.HIGH)
                            .build()
            );

            relays.put(gpioPin, output);
            relayStatus.put(gpioPin, false);
        }


        log.info("Initialized 8 GPIO relays");
    }

    /**
     * Activates a configured relay using its active-low output and updates the logical state.
     *
     * @param relayNumber relay identifier
     * @return resulting logical relay state
     * @throws NullPointerException if the relay is not configured
     */
    public boolean turnOn(int relayNumber) {
        if (!relayStatus.get(relayNumber)) {
            getRelay(relayNumber).low();
            relayStatus.put(relayNumber, true);
            log.info("Relay " + relayNumber + " ON");
        }
        return relayStatus.get(relayNumber);
    }

    /**
     * Deactivates a configured relay and updates the logical state.
     *
     * @param relayNumber relay identifier
     * @return resulting logical relay state
     * @throws NullPointerException if the relay is not configured
     */
    public boolean turnOff(int relayNumber) {
        if (relayStatus.get(relayNumber)) {
            getRelay(relayNumber).high();
            relayStatus.put(relayNumber, false);
            log.info("Relay " + relayNumber + " OFF");
        }
        return relayStatus.get(relayNumber);
    }

    /**
     * Activates every configured relay.
     */
    public void turnAllOn() {
        relays.keySet().forEach(this::turnOn);
    }

    /**
     * Deactivates every configured relay.
     */
    public void turnAllOff() {
        relays.keySet().forEach(this::turnOff);
    }

    /**
     * Returns the logical state of a configured relay.
     *
     * @param relayNumber relay identifier
     * @return {@code true} when on, otherwise {@code false}
     * @throws IllegalArgumentException if the relay is not configured
     */
    public boolean getStatus(int relayNumber) {
        getRelay(relayNumber);
        return relayStatus.get(relayNumber);
    }

    /**
     * Returns a mutable snapshot of all logical relay states.
     *
     * @return a copy of the relay-state map
     */
    public Map<Integer, Boolean> getAllStatus() {
        return new LinkedHashMap<>(relayStatus);
    }

    /**
     * Resolves the Pi4J output for a configured relay.
     *
     * @param relayNumber relay identifier
     * @return configured Pi4J output
     * @throws IllegalArgumentException if the relay is not configured
     */
    private DigitalOutput getRelay(int relayNumber) {

        DigitalOutput relay = relays.get(relayNumber);

        if (relay == null) {
            throw new IllegalArgumentException(
                    "Invalid relay number: " + relayNumber
            );
        }

        return relay;
    }

    /**
     * Turns off all configured relays and shuts down the Pi4J context if it was initialized.
     */
    @PreDestroy
    public void shutdown() {

        if (pi4j != null) {
            turnAllOff();
            pi4j.shutdown();
        }
    }
}
