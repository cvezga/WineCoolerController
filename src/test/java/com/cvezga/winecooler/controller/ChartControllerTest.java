package com.cvezga.winecooler.controller;

import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.service.ChartService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ChartControllerTest {

    private ChartService chartService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        chartService = new ChartService();
        mockMvc = MockMvcBuilders.standaloneSetup(new ChartController(chartService)).build();
    }

    @Test
    void returnsEmptyListsForBothChambers() throws Exception {
        mockMvc.perform(get("/api/v1/chart"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.upper.length()").value(0))
                .andExpect(jsonPath("$.lower.length()").value(0));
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
}