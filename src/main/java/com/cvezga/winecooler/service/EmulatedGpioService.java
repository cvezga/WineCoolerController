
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

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@Service
@ConditionalOnProperty(
        name = "winecooler.gpio.mode",
        havingValue = "emulated",
        matchIfMissing = true
)
public class EmulatedGpioService implements GpioService {


    private final Map<Integer, DigitalOutput> relays = new LinkedHashMap<>();

    // Logical relay status: true = ON, false = OFF
    private final Map<Integer, Boolean> relayStatus = new LinkedHashMap<>();
    private final ChamberState upperChamber;
    private final ChamberState lowerChamber;

    public EmulatedGpioService(@Qualifier("upperChamber") ChamberState upperChamber,
                               @Qualifier("lowerChamber") ChamberState lowerChamber){
        this.upperChamber = upperChamber;
        this.lowerChamber = lowerChamber;
    }

    @PostConstruct
    public void initialize() {

        upperChamber.getRelayGpios();

        int relayNumber=0;
        for (int gpioPin : upperChamber.getRelayGpios()) {
            relayStatus.put(+relayNumber, false);
        }
        for (int gpioPin : lowerChamber.getRelayGpios()) {
            relayStatus.put(+relayNumber, false);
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


    }
}
