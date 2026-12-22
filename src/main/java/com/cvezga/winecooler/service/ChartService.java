package com.cvezga.winecooler.service;

import com.cvezga.winecooler.enums.ChamberLocation;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

@Service
public class ChartService {

    private static final int MAX_ENTRIES = 1000;
    private final Map<ChamberLocation, List<ChartEntry>> temperatureEntries = new EnumMap<>(ChamberLocation.class);

    public synchronized void addTemperatureEntry(ChamberLocation chamberLocation, Double temperature) {
        temperatureEntries.computeIfAbsent(chamberLocation, k -> new LinkedList<>()).add(new ChartEntry(LocalDateTime.now(), temperature));
        if(temperatureEntries.get(chamberLocation).size() > MAX_ENTRIES) {
            temperatureEntries.get(chamberLocation).removeFirst();
        }
    }

    public synchronized List<ChartEntry> getTemperatureEntries(ChamberLocation chamberLocation) {
        return List.copyOf(temperatureEntries.getOrDefault(chamberLocation, List.of()));
    }


    public record ChartEntry(LocalDateTime timestamp, Double temperature) {
    }
}
