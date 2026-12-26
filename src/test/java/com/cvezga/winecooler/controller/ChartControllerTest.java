package com.cvezga.winecooler.controller;

import com.cvezga.winecooler.ChartTestDatabase;
import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.service.ChartService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabase;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChartControllerTest {

    private ChartService chartService;
    private MockMvc mockMvc;
    private EmbeddedDatabase database;

    @BeforeEach
    void setUp() {
        database = ChartTestDatabase.create();
        chartService = new ChartService(new JdbcTemplate(database));
        mockMvc = MockMvcBuilders.standaloneSetup(new ChartController(chartService)).build();
    }

    @AfterEach
    void tearDown() {
        database.shutdown();
    }

    @Test
    void returnsEmptyListsForBothChambers() throws Exception {
        mockMvc.perform(get("/api/v1/chart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.upper.length()").value(0))
                .andExpect(jsonPath("$.lower.length()").value(0))
                .andExpect(jsonPath("$.relayStates.upper.length()").value(0))
                .andExpect(jsonPath("$.relayStates.lower.length()").value(0));
    }

    @Test
    void returnsBothTemperatureHistories() throws Exception {
        chartService.addTemperatureEntry(ChamberLocation.UPPER, 12.5);
        chartService.addTemperatureEntry(ChamberLocation.LOWER, 13.25);

        mockMvc.perform(get("/api/v1/chart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.upper[0].temperature").value(12.5))
                .andExpect(jsonPath("$.upper[0].timestamp").exists())
                .andExpect(jsonPath("$.lower[0].temperature").value(13.25))
                .andExpect(jsonPath("$.lower[0].timestamp").exists());
    }

    @Test
    void addsRelayHistoriesWithoutChangingTemperatureFields() throws Exception {
        LocalDateTime start = LocalDateTime.of(2025, 4, 1, 10, 0);
        chartService.addTemperatureEntry(ChamberLocation.UPPER, start, 12.5);
        chartService.addTemperatureEntry(ChamberLocation.LOWER, start, 13.25);
        chartService.addRelayStateEntry(ChamberLocation.UPPER, "light", start, true);
        chartService.addRelayStateEntry(ChamberLocation.LOWER, "peltier", start, false);

        mockMvc.perform(get("/api/v1/chart")
                        .param("start", "2025-04-01 10:00")
                        .param("end", "2025-04-01 11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.upper[0].temperature").value(12.5))
                .andExpect(jsonPath("$.lower[0].temperature").value(13.25))
                .andExpect(jsonPath("$.relayStates.upper[0].relay").value("light"))
                .andExpect(jsonPath("$.relayStates.upper[0].on").value(true))
                .andExpect(jsonPath("$.relayStates.lower[0].relay").value("peltier"))
                .andExpect(jsonPath("$.relayStates.lower[0].on").value(false));
    }

    @Test
    void filtersBothHistoriesToAnInclusiveDateRange() throws Exception {
        LocalDateTime start = LocalDateTime.of(2025, 4, 1, 10, 0);
        chartService.addTemperatureEntry(ChamberLocation.UPPER, start.minusMinutes(1), 10.0);
        chartService.addTemperatureEntry(ChamberLocation.UPPER, start, 11.0);
        chartService.addTemperatureEntry(ChamberLocation.LOWER, start.plusHours(1), 12.0);
        chartService.addTemperatureEntry(ChamberLocation.UPPER, start.plusHours(1).plusMinutes(1), 13.0);

        mockMvc.perform(get("/api/v1/chart")
                        .param("start", "2025-04-01 10:00")
                        .param("end", "2025-04-01 11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.upper.length()").value(1))
                .andExpect(jsonPath("$.upper[0].temperature").value(11.0))
                .andExpect(jsonPath("$.lower.length()").value(1))
                .andExpect(jsonPath("$.lower[0].temperature").value(12.0));
    }

    @Test
    void defaultsToThePreviousDay() throws Exception {
        LocalDateTime now = LocalDateTime.now();
        chartService.addTemperatureEntry(ChamberLocation.UPPER, now.minusHours(23), 11.0);
        chartService.addTemperatureEntry(ChamberLocation.UPPER, now.minusHours(25), 9.0);

        mockMvc.perform(get("/api/v1/chart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.upper.length()").value(1))
                .andExpect(jsonPath("$.upper[0].temperature").value(11.0));
    }

    @Test
    void rejectsIncompleteMalformedAndShortDateRanges() throws Exception {
        mockMvc.perform(get("/api/v1/chart").param("start", "2025-04-01 10:00"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/chart")
                        .param("start", "not-a-date")
                        .param("end", "2025-04-01 11:00"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/v1/chart")
                        .param("start", "2025-04-01 10:00")
                        .param("end", "2025-04-01 10:59"))
                .andExpect(status().isBadRequest());
    }
}