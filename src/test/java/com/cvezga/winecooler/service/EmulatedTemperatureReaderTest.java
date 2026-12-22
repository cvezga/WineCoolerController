package com.cvezga.winecooler.service;

import com.cvezga.winecooler.ChartTestDatabase;
import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmulatedTemperatureReaderTest {

    @Test
    void recordsInitialTemperaturesForBothChambers() throws Exception {
        ChamberState upperChamber = new ChamberState();
        upperChamber.setChamberLocation(ChamberLocation.UPPER);
        ChamberState lowerChamber = new ChamberState();
        lowerChamber.setChamberLocation(ChamberLocation.LOWER);
        EmbeddedDatabase database = ChartTestDatabase.create();
        ChartService chartService = new ChartService(new JdbcTemplate(database));
        EmulatedTemperatureReader reader = new EmulatedTemperatureReader(upperChamber, lowerChamber, chartService);
        ReflectionTestUtils.setField(reader, "upperSensorId", "28-000000232521");
        ReflectionTestUtils.setField(reader, "lowerSensorId", "28-000000227c74");

        try {
            reader.readTemperature();
            reader.readTemperature();

            assertEquals(1, chartService.getTemperatureEntries(ChamberLocation.UPPER).size());
            assertEquals(1, chartService.getTemperatureEntries(ChamberLocation.LOWER).size());
            assertEquals(32.0, chartService.getTemperatureEntries(ChamberLocation.UPPER).getFirst().temperature());
            assertEquals(32.0, chartService.getTemperatureEntries(ChamberLocation.LOWER).getFirst().temperature());
        } finally {
            database.shutdown();
        }
    }
}