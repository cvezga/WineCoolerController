package com.cvezga.winecooler.service;

import com.cvezga.winecooler.enums.ChamberLocation;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TemperatureSetpointStore {

    private final JdbcTemplate jdbcTemplate;

    public TemperatureSetpointStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Loads a chamber's saved target temperature, if one has been stored.
     *
     * @param chamberLocation chamber whose target is requested
     * @return the saved target, or empty when the chamber has no saved target
     */
    public Optional<Double> findTemperatureDefault(ChamberLocation chamberLocation) {
        try {
            return Optional.of(jdbcTemplate.queryForObject(
                    "SELECT temperature FROM chamber_temperature_setpoint WHERE chamber = ?",
                    Double.class, chamberLocation.name()));
        } catch (EmptyResultDataAccessException exception) {
            return Optional.empty();
        }
    }

    /**
     * Inserts or replaces the target temperature for a chamber.
     *
     * @param chamberLocation chamber whose target is saved
     * @param temperatureDefault target temperature in degrees Celsius
     */
    public void saveTemperatureDefault(ChamberLocation chamberLocation, Double temperatureDefault) {
        jdbcTemplate.update("MERGE INTO chamber_temperature_setpoint (chamber, temperature) KEY (chamber) VALUES (?, ?)",
                chamberLocation.name(), temperatureDefault);
    }
}