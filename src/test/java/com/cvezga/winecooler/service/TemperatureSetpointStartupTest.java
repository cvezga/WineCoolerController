package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.ChamberState;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class TemperatureSetpointStartupTest {

    private static final String DATABASE_URL = "jdbc:h2:mem:setpoint-startup;DB_CLOSE_DELAY=-1";

    @Autowired
    @Qualifier("upperChamber")
    private ChamberState upperChamber;

    @Autowired
    @Qualifier("lowerChamber")
    private ChamberState lowerChamber;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        JdbcTemplate seed = new JdbcTemplate(new DriverManagerDataSource(DATABASE_URL, "sa", ""));
        seed.execute("CREATE TABLE IF NOT EXISTS chamber_temperature_setpoint (chamber VARCHAR(16) PRIMARY KEY, temperature DOUBLE PRECISION NOT NULL)");
        seed.update("MERGE INTO chamber_temperature_setpoint (chamber, temperature) KEY (chamber) VALUES (?, ?)", "UPPER", 15.0);

        registry.add("spring.datasource.url", () -> DATABASE_URL);
        registry.add("winecooler.gpio.mode", () -> "emulated");
        registry.add("temp.temperature.default", () -> 9.0);
    }

    @Test
    void restoresSavedSetpointAndFallsBackIndependentlyToConfiguredDefault() {
        assertEquals(15.0, upperChamber.getTemperatureDefault());
        assertEquals(17.0, upperChamber.getMinTemperature());
        assertEquals(19.0, upperChamber.getMaxTemperature());

        assertEquals(9.0, lowerChamber.getTemperatureDefault());
        assertEquals(11.0, lowerChamber.getMinTemperature());
        assertEquals(13.0, lowerChamber.getMaxTemperature());
    }

    @Test
    void startupSchemaInitializationPreservesTemperatureHistory() {
        assertEquals(1, jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = 'TEMPERATURE_HISTORY'", Integer.class));
    }
}