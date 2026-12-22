package com.cvezga.winecooler.service;

import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.service.ChartService.ChartEntry;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChartServiceTest {

    private final ChartService chartService = new ChartService();

    @Test
    void returnsAnEmptyHistoryForChamberWithoutReadings() {
        assertEquals(List.of(), chartService.getTemperatureEntries(ChamberLocation.UPPER));
    }

    @Test
    void returnsAnImmutableSnapshotAndRetainsOnlyTheLatestThousandEntries() {
        for (int temperature = 0; temperature <= 1000; temperature++) {
            chartService.addTemperatureEntry(ChamberLocation.UPPER, (double) temperature);
        }

        List<ChartEntry> snapshot = chartService.getTemperatureEntries(ChamberLocation.UPPER);

        assertEquals(1000, snapshot.size());
        assertEquals(1.0, snapshot.getFirst().temperature());
        assertEquals(1000.0, snapshot.getLast().temperature());
        assertThrows(UnsupportedOperationException.class, snapshot::clear);

        chartService.addTemperatureEntry(ChamberLocation.UPPER, 1001.0);
        assertEquals(1000, snapshot.size());
        List<ChartEntry> updatedHistory = chartService.getTemperatureEntries(ChamberLocation.UPPER);
        assertEquals(1000, updatedHistory.size());
        assertEquals(1001.0, updatedHistory.getLast().temperature());
    }
}