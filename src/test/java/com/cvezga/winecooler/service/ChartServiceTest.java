package com.cvezga.winecooler.service;

import com.cvezga.winecooler.ChartTestDatabase;
import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.service.ChartService.ChartEntry;
import com.cvezga.winecooler.service.ChartService.RelayStateEntry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChartServiceTest {

    private EmbeddedDatabase database;
    private ChartService chartService;

    @BeforeEach
    void setUp() {
        database = ChartTestDatabase.create();
        chartService = new ChartService(new JdbcTemplate(database));
    }

    @AfterEach
    void tearDown() {
        database.shutdown();
    }

    @Test
    void returnsAnEmptyHistoryForChamberWithoutReadings() {
        assertEquals(List.of(), chartService.getTemperatureEntries(ChamberLocation.UPPER));
    }

    @Test
    void returnsAnImmutableSnapshotWithoutTruncatingHistory() {
        LocalDateTime start = LocalDateTime.of(2025, 1, 1, 0, 0);
        for (int temperature = 0; temperature <= 10_000; temperature++) {
            chartService.addTemperatureEntry(ChamberLocation.UPPER, start.plusMinutes(temperature), (double) temperature);
        }

        List<ChartEntry> snapshot = chartService.getTemperatureEntries(ChamberLocation.UPPER);

        assertEquals(10_001, snapshot.size());
        assertEquals(0.0, snapshot.getFirst().temperature());
        assertEquals(10_000.0, snapshot.getLast().temperature());
        assertThrows(UnsupportedOperationException.class, snapshot::clear);

        chartService.addTemperatureEntry(ChamberLocation.UPPER, start.plusMinutes(10_001), 10_001.0);
        assertEquals(10_001, snapshot.size());
        assertEquals(10_002, chartService.getTemperatureEntries(ChamberLocation.UPPER).size());
    }

    @Test
    void filtersInclusivelyByChamberAndOrdersByTimestamp() {
        LocalDateTime start = LocalDateTime.of(2025, 2, 1, 10, 0);
        chartService.addTemperatureEntry(ChamberLocation.UPPER, start.plusHours(1), 12.0);
        chartService.addTemperatureEntry(ChamberLocation.LOWER, start, 20.0);
        chartService.addTemperatureEntry(ChamberLocation.UPPER, start, 11.0);
        chartService.addTemperatureEntry(ChamberLocation.UPPER, start.plusHours(2), 13.0);

        List<ChartEntry> result = chartService.getTemperatureEntries(
                ChamberLocation.UPPER, start, start.plusHours(1));

        assertEquals(List.of(11.0, 12.0), result.stream().map(ChartEntry::temperature).toList());
        assertEquals(List.of(start, start.plusHours(1)), result.stream().map(ChartEntry::timestamp).toList());
    }

    @Test
    void persistsReadingsAfterReopeningTheFileDatabase(@TempDir Path tempDirectory) {
        String url = "jdbc:h2:file:" + tempDirectory.resolve("temperature-history");
        DriverManagerDataSource initialDataSource = fileDataSource(url);
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql")).execute(initialDataSource);
        ChartService initialService = new ChartService(new JdbcTemplate(initialDataSource));
        LocalDateTime timestamp = LocalDateTime.of(2025, 3, 1, 8, 30);

        initialService.addTemperatureEntry(ChamberLocation.LOWER, timestamp, 14.5);

        ChartService reopenedService = new ChartService(new JdbcTemplate(fileDataSource(url)));
        assertEquals(List.of(new ChartEntry(timestamp, 14.5)),
                reopenedService.getTemperatureEntries(ChamberLocation.LOWER));
    }

    @Test
    void includesLatestCarryInAndInclusiveRangeChangesForEachChamberAndRelay() {
        LocalDateTime start = LocalDateTime.of(2025, 4, 1, 10, 0);
        LocalDateTime end = start.plusHours(1);
        chartService.addRelayStateEntry(ChamberLocation.UPPER, "light", start.minusMinutes(20), false);
        chartService.addRelayStateEntry(ChamberLocation.UPPER, "light", start.minusMinutes(10), true);
        chartService.addRelayStateEntry(ChamberLocation.UPPER, "internalFan", start.minusMinutes(1), true);
        chartService.addRelayStateEntry(ChamberLocation.UPPER, "light", start, false);
        chartService.addRelayStateEntry(ChamberLocation.LOWER, "light", start, false);
        chartService.addRelayStateEntry(ChamberLocation.LOWER, "peltier", start.plusMinutes(30), true);
        chartService.addRelayStateEntry(ChamberLocation.UPPER, "light", end, true);
        chartService.addRelayStateEntry(ChamberLocation.UPPER, "light", end.plusMinutes(1), false);

        assertEquals(List.of(
                        new RelayStateEntry(start.minusMinutes(10), "light", true),
                        new RelayStateEntry(start.minusMinutes(1), "internalFan", true),
                        new RelayStateEntry(start, "light", false),
                        new RelayStateEntry(end, "light", true)),
                chartService.getRelayStateEntries(ChamberLocation.UPPER, start, end));
        assertEquals(List.of(
                        new RelayStateEntry(start, "light", false),
                        new RelayStateEntry(start.plusMinutes(30), "peltier", true)),
                chartService.getRelayStateEntries(ChamberLocation.LOWER, start, end));
    }

    private DriverManagerDataSource fileDataSource(String url) {
        DriverManagerDataSource dataSource = new DriverManagerDataSource();
        dataSource.setDriverClassName("org.h2.Driver");
        dataSource.setUrl(url);
        dataSource.setUsername("sa");
        dataSource.setPassword("");
        return dataSource;
    }
}