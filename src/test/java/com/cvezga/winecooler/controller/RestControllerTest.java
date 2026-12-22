package com.cvezga.winecooler.controller;

import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.service.WineCoolerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class RestControllerTest {

    private WineCoolerService wineCoolerService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        wineCoolerService = new WineCoolerService(null, null, new ChamberState(), new ChamberState(), null);
        RestController controller = new RestController(null, null, wineCoolerService, new ChamberState(), new ChamberState());
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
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