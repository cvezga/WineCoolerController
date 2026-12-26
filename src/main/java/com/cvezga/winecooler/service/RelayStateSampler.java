package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class RelayStateSampler {

    private final GpioService gpioService;
    private final ChartService chartService;
    private final List<Relay> relays;
    private final Map<RelayKey, Boolean> lastStates = new HashMap<>();

    public RelayStateSampler(GpioService gpioService, ChartService chartService,
                             @Qualifier("upperChamber") ChamberState upperChamber,
                             @Qualifier("lowerChamber") ChamberState lowerChamber) {
        this.gpioService = gpioService;
        this.chartService = chartService;
        this.relays = List.of(
                new Relay(ChamberLocation.UPPER, "light", upperChamber.getLightRelay()),
                new Relay(ChamberLocation.UPPER, "internalFan", upperChamber.getInternalFanRelay()),
                new Relay(ChamberLocation.UPPER, "externalFan", upperChamber.getExternalFanRelay()),
                new Relay(ChamberLocation.UPPER, "peltier", upperChamber.getPeltierRelay()),
                new Relay(ChamberLocation.LOWER, "light", lowerChamber.getLightRelay()),
                new Relay(ChamberLocation.LOWER, "internalFan", lowerChamber.getInternalFanRelay()),
                new Relay(ChamberLocation.LOWER, "externalFan", lowerChamber.getExternalFanRelay()),
                new Relay(ChamberLocation.LOWER, "peltier", lowerChamber.getPeltierRelay())
        );
    }

    @PostConstruct
    public void recordInitialRelayStates() {
        captureRelayStateChanges();
    }

    @Scheduled(fixedRate = 1000)
    public void captureRelayStateChanges() {
        LocalDateTime timestamp = LocalDateTime.now();
        for (Relay relay : relays) {
            boolean on = gpioService.getStatus(relay.gpio());
            RelayKey key = new RelayKey(relay.chamber(), relay.name());
            if (!Objects.equals(lastStates.get(key), on)) {
                chartService.addRelayStateEntry(relay.chamber(), relay.name(), timestamp, on);
                lastStates.put(key, on);
            }
        }
    }

    private record Relay(ChamberLocation chamber, String name, int gpio) {
    }

    private record RelayKey(ChamberLocation chamber, String name) {
    }
}