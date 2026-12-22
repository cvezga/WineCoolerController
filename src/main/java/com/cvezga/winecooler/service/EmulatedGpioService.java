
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

    public boolean turnOn(int relayNumber) {
        if (!relayStatus.get(relayNumber)) {
            relayStatus.put(relayNumber, true);
            log.info("Relay " + relayNumber + " ON");
        }
        return relayStatus.get(relayNumber);
    }

    public boolean turnOff(int relayNumber) {
        if (relayStatus.get(relayNumber)) {
            Boolean put = relayStatus.put(relayNumber, false);
            log.info("Relay " + relayNumber + " OFF");
        }

        return relayStatus.get(relayNumber);
    }

    public void turnAllOn() {
        //relays.keySet().forEach(this::turnOn);
    }

    public void turnAllOff() {
        //relays.keySet().forEach(this::turnOff);
    }

    public boolean getStatus(int relayNumber) {
        return relayStatus.get(relayNumber);
    }

    public Map<Integer, Boolean> getAllStatus() {
        return new LinkedHashMap<>(relayStatus);
    }


    @PreDestroy
    public void shutdown() {


    }
}
