package com.cvezga.winecooler.controller;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

class WebControllerTest {

    @Test
    void servesTheTemperatureChartPage() throws Exception {
        MockMvcBuilders.standaloneSetup(new WebController())
                .setViewResolvers((viewName, locale) -> (model, request, response) -> {})
                .build()
                .perform(get("/chart"))
                .andExpect(status().isOk())
                .andExpect(view().name("chart"));
    }
}