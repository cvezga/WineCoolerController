
package com.cvezga.winecooler.service;

import com.pi4j.Pi4J;
import com.pi4j.context.Context;
import com.pi4j.io.gpio.digital.DigitalOutput;
import com.pi4j.io.gpio.digital.DigitalState;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
@ConditionalOnProperty(
        name = "winecooler.gpio.mode",
        havingValue = "real"
)
public class RealGpioService implements GpioService {

    private static final int[] GPIO_PINS = {
            5, 6, 13, 16, 19, 20, 21, 26
    };

    private Context pi4j;

    private final Map<Integer, DigitalOutput> relays = new LinkedHashMap<>();

    // Logical relay status: true = ON, false = OFF
    private final Map<Integer, Boolean> relayStatus = new LinkedHashMap<>();

    @PostConstruct
    public void initialize() {

        pi4j = Pi4J.newAutoContext();

        for (int i = 0; i < GPIO_PINS.length; i++) {

            int relayNumber = i + 1;
            int gpioPin = GPIO_PINS[i];

            DigitalOutput output = pi4j.create(
                    DigitalOutput.newConfigBuilder(pi4j)
                            .id("relay-" + relayNumber)
                            .name("Wine Cooler Relay " + relayNumber)
                            .bcm(gpioPin)
                            .initial(DigitalState.HIGH)
                            .shutdown(DigitalState.HIGH)
                            .build()
            );

            relays.put(relayNumber, output);
            relayStatus.put(relayNumber, false);
        }


        log.info("Initialized 8 GPIO relays");
    }

    public boolean turnOn(int relayNumber) {

        getRelay(relayNumber).low();
        Boolean put = relayStatus.put(relayNumber, true);
        log.info("Relay " + relayNumber + " ON");

        return put;
    }

    public boolean turnOff(int relayNumber) {

        getRelay(relayNumber).high();
        Boolean put = relayStatus.put(relayNumber, false);
        log.info("Relay " + relayNumber + " OFF");

        return put;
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
