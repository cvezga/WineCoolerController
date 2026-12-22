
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

    Integer[] GPIO_PINS;
    private Context pi4j;

    private final Map<Integer, DigitalOutput> relays = new LinkedHashMap<>();

    // Logical relay status: true = ON, false = OFF
    private final Map<Integer, Boolean> relayStatus = new LinkedHashMap<>();


    public RealGpioService(@Qualifier("upperChamber") ChamberState upperChamber,
                           @Qualifier("lowerChamber") ChamberState lowerChamber) {


        List<Integer> pins = new ArrayList<>();
        pins.addAll(upperChamber.getRelayGpios());
        pins.addAll(lowerChamber.getRelayGpios());

        Set<Integer> checkDupPins = new HashSet<>();
        if (checkDupPins.size() != pins.size()) {
            throw new RuntimeException("The are duplicated gpoi assigned!");
        }

        GPIO_PINS = (Integer[]) pins.toArray();

    }


    @PostConstruct
    public void initialize() {

        pi4j = Pi4J.newAutoContext();

        for (int i = 0; i < GPIO_PINS.length; i++) {

            int gpioPin = GPIO_PINS[i];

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

    public boolean turnOn(int relayNumber) {
        if (!relayStatus.get(relayNumber)) {
            getRelay(relayNumber).low();
            relayStatus.put(relayNumber, true);
            log.info("Relay " + relayNumber + " ON");
        }
        return relayStatus.get(relayNumber);
    }

    public boolean turnOff(int relayNumber) {
        if (relayStatus.get(relayNumber)) {
            getRelay(relayNumber).high();
            relayStatus.put(relayNumber, false);
            log.info("Relay " + relayNumber + " OFF");
        }
        return relayStatus.get(relayNumber);
    }

    public void turnAllOn() {
        relays.keySet().forEach(this::turnOn);
    }

    public void turnAllOff() {
        relays.keySet().forEach(this::turnOff);
    }

    public boolean getStatus(int relayNumber) {
        getRelay(relayNumber);
        return relayStatus.get(relayNumber);
    }

    public Map<Integer, Boolean> getAllStatus() {
        return new LinkedHashMap<>(relayStatus);
    }

    private DigitalOutput getRelay(int relayNumber) {

        DigitalOutput relay = relays.get(relayNumber);

        if (relay == null) {
            throw new IllegalArgumentException(
                    "Invalid relay number: " + relayNumber
            );
        }

        return relay;
    }

    @PreDestroy
    public void shutdown() {

        if (pi4j != null) {
            turnAllOff();
            pi4j.shutdown();
        }
    }
}
