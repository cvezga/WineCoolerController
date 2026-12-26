package com.cvezga.winecooler.service;

import com.cvezga.winecooler.ChartTestDatabase;
import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.enums.OnOffState;
import com.cvezga.winecooler.service.ChartService.RelayStateEntry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RelayStateSamplerTest {

    private EmbeddedDatabase database;
    private ChartService chartService;
    private FakeGpioService gpioService;
    private RelayStateSampler sampler;

    @BeforeEach
    void setUp() {
        database = ChartTestDatabase.create();
        chartService = new ChartService(new JdbcTemplate(database));
        gpioService = new FakeGpioService();
        sampler = new RelayStateSampler(gpioService, chartService, chamber("upper", ChamberLocation.UPPER, 1),
                chamber("lower", ChamberLocation.LOWER, 5));
    }

    @AfterEach
    void tearDown() {
        database.shutdown();
    }

    @Test
    void recordsInitialStateForEveryRelayAndSkipsUnchangedSamples() {
        sampler.captureRelayStateChanges();
        sampler.captureRelayStateChanges();

        assertEquals(8, countRelayEntries());
        assertEquals(4, relayHistory(ChamberLocation.UPPER).size());
        assertEquals(4, relayHistory(ChamberLocation.LOWER).size());
    }

    @Test
    void recordsOnlyChangedRelayStatesForBothChambers() {
        sampler.captureRelayStateChanges();
        gpioService.turnOn(1);
        gpioService.turnOn(8);
        sampler.captureRelayStateChanges();
        sampler.captureRelayStateChanges();

        assertEquals(10, countRelayEntries());
        List<RelayStateEntry> upperEntries = relayHistory(ChamberLocation.UPPER);
        List<RelayStateEntry> lowerEntries = relayHistory(ChamberLocation.LOWER);
        assertEquals(List.of("light", "internalFan", "externalFan", "peltier", "light"),
                upperEntries.stream().map(RelayStateEntry::relay).toList());
        assertEquals(List.of("light", "internalFan", "externalFan", "peltier", "peltier"),
                lowerEntries.stream().map(RelayStateEntry::relay).toList());
        assertTrue(upperEntries.getLast().on());
        assertTrue(lowerEntries.getLast().on());
    }

    private List<RelayStateEntry> relayHistory(ChamberLocation chamber) {
        LocalDateTime now = LocalDateTime.now();
        return chartService.getRelayStateEntries(chamber, now.minusMinutes(1), now.plusMinutes(1));
    }

    private long countRelayEntries() {
        return new JdbcTemplate(database).queryForObject("SELECT COUNT(*) FROM relay_state_history", Long.class);
    }

    private ChamberState chamber(String name, ChamberLocation location, int firstGpio) {
        return new ChamberState(name, location, OnOffState.OFF, firstGpio, firstGpio + 2, firstGpio + 1,
                firstGpio + 3, 10.0, 15.0, 12.0, 3);
    }

    private static class FakeGpioService implements GpioService {
        private final Map<Integer, Boolean> states = new HashMap<>(Map.of(
                1, false, 2, false, 3, false, 4, false,
                5, false, 6, false, 7, false, 8, false));

        @Override
        public boolean turnOn(int relayNumber) {
            states.put(relayNumber, true);
            return true;
        }

        @Override
        public boolean turnOff(int relayNumber) {
            states.put(relayNumber, false);
            return false;
        }

        @Override
        public void turnAllOn() {
            states.replaceAll((relay, state) -> true);
        }

        @Override
        public void turnAllOff() {
            states.replaceAll((relay, state) -> false);
        }

        @Override
        public boolean getStatus(int relayNumber) {
            return states.get(relayNumber);
        }

        @Override
        public Map<Integer, Boolean> getAllStatus() {
            return Map.copyOf(states);
        }

        @Override
        public void shutdown() {
        }
    }
}