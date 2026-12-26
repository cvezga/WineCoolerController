package com.cvezga.winecooler.service;

import com.cvezga.winecooler.enums.ChamberLocation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ChartService {

    private final JdbcTemplate jdbcTemplate;

    public ChartService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Stores a temperature reading using the current local date and time.
     *
     * @param chamberLocation chamber associated with the reading
     * @param temperature temperature in degrees Celsius
     */
    public void addTemperatureEntry(ChamberLocation chamberLocation, Double temperature) {
        addTemperatureEntry(chamberLocation, LocalDateTime.now(), temperature);
    }

    /**
     * Inserts a temperature reading into the history table at the supplied timestamp.
     *
     * @param chamberLocation chamber associated with the reading
     * @param timestamp local date and time to persist
     * @param temperature temperature in degrees Celsius
     */
    public void addTemperatureEntry(ChamberLocation chamberLocation, LocalDateTime timestamp, Double temperature) {
        jdbcTemplate.update("INSERT INTO temperature_history (chamber, recorded_at, temperature) VALUES (?, ?, ?)",
                chamberLocation.name(), Timestamp.valueOf(timestamp), temperature);
    }

    /**
     * Loads all history entries for one chamber in timestamp and insertion order.
     *
     * @param chamberLocation chamber whose history is requested
     * @return an immutable copy of the matching entries
     */
    public List<ChartEntry> getTemperatureEntries(ChamberLocation chamberLocation) {
        return List.copyOf(jdbcTemplate.query(
                "SELECT recorded_at, temperature FROM temperature_history WHERE chamber = ? ORDER BY recorded_at, id",
                (resultSet, rowNumber) -> new ChartEntry(resultSet.getTimestamp("recorded_at").toLocalDateTime(),
                        resultSet.getDouble("temperature")),
                chamberLocation.name()));
    }

    /**
     * Loads entries for one chamber whose timestamps fall within the inclusive range.
     * Results are ordered by timestamp and then insertion id.
     *
     * @param chamberLocation chamber whose history is requested
     * @param start inclusive lower timestamp bound
     * @param end inclusive upper timestamp bound
     * @return an immutable copy of the matching entries
     */
    public List<ChartEntry> getTemperatureEntries(ChamberLocation chamberLocation, LocalDateTime start, LocalDateTime end) {
        return List.copyOf(jdbcTemplate.query(
                "SELECT recorded_at, temperature FROM temperature_history WHERE chamber = ? AND recorded_at >= ? AND recorded_at <= ? ORDER BY recorded_at, id",
                (resultSet, rowNumber) -> new ChartEntry(resultSet.getTimestamp("recorded_at").toLocalDateTime(),
                        resultSet.getDouble("temperature")),
                chamberLocation.name(), Timestamp.valueOf(start), Timestamp.valueOf(end)));
    }

    /**
     * Inserts a relay-state change into the history table at the supplied timestamp.
     *
     * @param chamberLocation chamber associated with the relay
     * @param relayName logical relay name
     * @param timestamp local date and time to persist
     * @param on whether the relay is on
     */
    public void addRelayStateEntry(ChamberLocation chamberLocation, String relayName, LocalDateTime timestamp, boolean on) {
        jdbcTemplate.update("INSERT INTO relay_state_history (chamber, relay_name, recorded_at, is_on) VALUES (?, ?, ?, ?)",
                chamberLocation.name(), relayName, Timestamp.valueOf(timestamp), on);
    }

    /**
     * Loads relay changes in the inclusive range, along with the last known state for
     * each relay before the range so callers can draw its state at the range start.
     *
     * @param chamberLocation chamber whose relay history is requested
     * @param start inclusive lower timestamp bound
     * @param end inclusive upper timestamp bound
     * @return an immutable copy of the matching entries and carry-in states
     */
    public List<RelayStateEntry> getRelayStateEntries(ChamberLocation chamberLocation, LocalDateTime start, LocalDateTime end) {
        List<RelayStateEntry> entries = new ArrayList<>(jdbcTemplate.query(
                "SELECT history.relay_name, history.recorded_at, history.is_on " +
                        "FROM relay_state_history history " +
                        "WHERE history.chamber = ? AND history.recorded_at < ? " +
                        "AND NOT EXISTS (SELECT 1 FROM relay_state_history newer " +
                        "WHERE newer.chamber = history.chamber AND newer.relay_name = history.relay_name " +
                        "AND newer.recorded_at < ? AND (newer.recorded_at > history.recorded_at " +
                        "OR (newer.recorded_at = history.recorded_at AND newer.id > history.id))) " +
                        "ORDER BY history.recorded_at, history.id",
                (resultSet, rowNumber) -> new RelayStateEntry(resultSet.getTimestamp("recorded_at").toLocalDateTime(),
                        resultSet.getString("relay_name"), resultSet.getBoolean("is_on")),
                chamberLocation.name(), Timestamp.valueOf(start), Timestamp.valueOf(start)));
        entries.addAll(jdbcTemplate.query(
                "SELECT relay_name, recorded_at, is_on FROM relay_state_history " +
                        "WHERE chamber = ? AND recorded_at >= ? AND recorded_at <= ? ORDER BY recorded_at, id",
                (resultSet, rowNumber) -> new RelayStateEntry(resultSet.getTimestamp("recorded_at").toLocalDateTime(),
                        resultSet.getString("relay_name"), resultSet.getBoolean("is_on")),
                chamberLocation.name(), Timestamp.valueOf(start), Timestamp.valueOf(end)));
        return List.copyOf(entries);
    }

    public record ChartEntry(LocalDateTime timestamp, Double temperature) {
    }

    public record RelayStateEntry(LocalDateTime timestamp, String relay, boolean on) {
    }
}
