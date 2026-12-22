package com.cvezga.winecooler.service;

import com.cvezga.winecooler.enums.ChamberLocation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ChartService {

    private final JdbcTemplate jdbcTemplate;

    public ChartService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void addTemperatureEntry(ChamberLocation chamberLocation, Double temperature) {
        addTemperatureEntry(chamberLocation, LocalDateTime.now(), temperature);
    }

    public void addTemperatureEntry(ChamberLocation chamberLocation, LocalDateTime timestamp, Double temperature) {
        jdbcTemplate.update("INSERT INTO temperature_history (chamber, recorded_at, temperature) VALUES (?, ?, ?)",
                chamberLocation.name(), Timestamp.valueOf(timestamp), temperature);
    }

    public List<ChartEntry> getTemperatureEntries(ChamberLocation chamberLocation) {
        return List.copyOf(jdbcTemplate.query(
                "SELECT recorded_at, temperature FROM temperature_history WHERE chamber = ? ORDER BY recorded_at, id",
                (resultSet, rowNumber) -> new ChartEntry(resultSet.getTimestamp("recorded_at").toLocalDateTime(),
                        resultSet.getDouble("temperature")),
                chamberLocation.name()));
    }

    public List<ChartEntry> getTemperatureEntries(ChamberLocation chamberLocation, LocalDateTime start, LocalDateTime end) {
        return List.copyOf(jdbcTemplate.query(
                "SELECT recorded_at, temperature FROM temperature_history WHERE chamber = ? AND recorded_at >= ? AND recorded_at <= ? ORDER BY recorded_at, id",
                (resultSet, rowNumber) -> new ChartEntry(resultSet.getTimestamp("recorded_at").toLocalDateTime(),
                        resultSet.getDouble("temperature")),
                chamberLocation.name(), Timestamp.valueOf(start), Timestamp.valueOf(end)));
    }


    public record ChartEntry(LocalDateTime timestamp, Double temperature) {
    }
}
