package com.cvezga.winecooler.controller;

import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.service.ChamberService;
import com.cvezga.winecooler.service.WineCoolerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.util.ReflectionTestUtils;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RestControllerTest {

    private WineCoolerService wineCoolerService;
    private ChamberService chamberService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        wineCoolerService = new WineCoolerService(null, null, new ChamberState(), new ChamberState(), null);
        chamberService = new ChamberService(null, new ChamberState(), new ChamberState(), null);
        ReflectionTestUtils.setField(chamberService, "temperatureMinimum", 6.0);
        ReflectionTestUtils.setField(chamberService, "temperatureMaximum", 19.0);
        RestController controller = new RestController(null, chamberService, wineCoolerService, new ChamberState(), new ChamberState());
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void reportsConfiguredTemperatureLimits() throws Exception {
        mockMvc.perform(get("/api/v1/temperature/limits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.min").value(6.0))
                .andExpect(jsonPath("$.max").value(19.0));
    }

    @Test
    void reportsInitialStateAndOnOffTransitions() throws Exception {
        mockMvc.perform(get("/api/v1/winecooler"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("ON"));

        mockMvc.perform(put("/api/v1/winecooler/off"))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));

        mockMvc.perform(get("/api/v1/winecooler"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("OFF"));

        mockMvc.perform(put("/api/v1/winecooler/on"))
                .andExpect(status().isOk())
                .andExpect(content().string("ok"));

        mockMvc.perform(get("/api/v1/winecooler"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").value("ON"));
    }
}