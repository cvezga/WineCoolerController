package com.cvezga.winecooler.controller;

import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.service.ChartService;
import com.cvezga.winecooler.service.ChartService.ChartEntry;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/v1/chart")
public class ChartController {

    private final ChartService chartService;

    public ChartController(ChartService chartService) {
        this.chartService = chartService;
    }

    @GetMapping
    public Map<String, List<ChartEntry>> getTemperatureHistory() {
        return Map.of(
                "upper", chartService.getTemperatureEntries(ChamberLocation.UPPER),
                "lower", chartService.getTemperatureEntries(ChamberLocation.LOWER)
        );
    }
}