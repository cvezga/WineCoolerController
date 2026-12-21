package com.cvezga.winecooler.controller;

import com.cvezga.winecooler.dto.Chamber;
import com.cvezga.winecooler.service.ChamberService;
import com.cvezga.winecooler.service.TemperatureReader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.List;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/v1")
public class RestController {

    private final TemperatureReader temperatureReader;
    private final ChamberService chamberService;

    public RestController(TemperatureReader temperatureReader, ChamberService chamberService) {
        this.temperatureReader = temperatureReader;
        this.chamberService = chamberService;
    }

    @GetMapping("/temperature")
    public List<Double> temperature() {
        List<Double> list = new ArrayList<>();

        list.add(temperatureReader.getTemperature("upper"));
        list.add(temperatureReader.getTemperature("lower"));

        return list;
    }

    @PutMapping("/{chamber}/light/on")
    public boolean turnLightOn(@PathVariable String chamber) {
        Chamber.ChamberLocation chamberLocation = Chamber.ChamberLocation.valueOf(chamber);

        return chamberService.turnOnLight(chamberLocation);
    }

    @PutMapping("/{chamber}/light/off")
    public boolean turnLightOff(@PathVariable String chamber) {
        Chamber.ChamberLocation chamberLocation = Chamber.ChamberLocation.valueOf(chamber);

        return chamberService.turnOffLight(chamberLocation);
    }


}
