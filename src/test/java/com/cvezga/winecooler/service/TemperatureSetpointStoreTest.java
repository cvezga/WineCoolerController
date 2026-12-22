package com.cvezga.winecooler.service;

import com.cvezga.winecooler.enums.ChamberLocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class TemperatureSetpointStoreTest {

    @TempDir
    Path temporaryDirectory;

    @Test
    void restoresIndependentTargetsAfterReopeningFileBackedDatabase() {
        String databaseUrl = "jdbc:h2:file:" + temporaryDirectory.resolve("temperature-setpoints").toAbsolutePath();
        DriverManagerDataSource firstDataSource = new DriverManagerDataSource(databaseUrl, "sa", "");
        new ResourceDatabasePopulator(new ClassPathResource("schema.sql"))
                .execute(firstDataSource);
        TemperatureSetpointStore firstStore = new TemperatureSetpointStore(new JdbcTemplate(firstDataSource));

        firstStore.saveTemperatureDefault(ChamberLocation.UPPER, 14.5);
        firstStore.saveTemperatureDefault(ChamberLocation.LOWER, 8.0);

        DriverManagerDataSource reopenedDataSource = new DriverManagerDataSource(databaseUrl, "sa", "");
        TemperatureSetpointStore reopenedStore = new TemperatureSetpointStore(new JdbcTemplate(reopenedDataSource));

        assertEquals(14.5, reopenedStore.findTemperatureDefault(ChamberLocation.UPPER).orElseThrow());
        assertEquals(8.0, reopenedStore.findTemperatureDefault(ChamberLocation.LOWER).orElseThrow());
    }
}