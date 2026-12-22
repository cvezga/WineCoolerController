package com.cvezga.winecooler.controller;

import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.enums.OnOffState;
import com.cvezga.winecooler.service.ChamberService;
import com.cvezga.winecooler.service.RealTemperatureReader;
import com.cvezga.winecooler.service.TemperatureReader;
import com.cvezga.winecooler.service.WineCoolerService;
import org.springframework.beans.factory.annotation.Qualifier;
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
    private final ChamberState upperChamberState;
    private final ChamberState lowerChamberState;
    private final WineCoolerService winCoolerService;

    public RestController(TemperatureReader temperatureReader, ChamberService chamberService, WineCoolerService winCoolerService,
                          @Qualifier("upperChamber") ChamberState upperChamber,
                          @Qualifier("lowerChamber") ChamberState lowerChamber) {
        this.temperatureReader = temperatureReader;
        this.chamberService = chamberService;
        this.upperChamberState = upperChamber;
        this.lowerChamberState = lowerChamber;
        this.winCoolerService = winCoolerService;
    }

    @GetMapping("/temperature")
    public List<Double> temperature() {
        List<Double> list = new ArrayList<>();

        list.add(temperatureReader.getTemperature(ChamberLocation.UPPER));
        list.add(temperatureReader.getTemperature(ChamberLocation.LOWER));

        return list;
    }

    @PutMapping("/chamber/{chamber}/light/on")
    public boolean turnLightOn(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.turnOnLight(chamberLocation);
    }

    @PutMapping("/chamber/{chamber}/light/off")
    public boolean turnLightOff(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.turnOffLight(chamberLocation);
   }

    @PutMapping("/chamber/{chamber}/state/on")
    public boolean turnOnChamber(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.turnOnChamber(chamberLocation);
    }

    @PutMapping("/chamber/{chamber}/state/off")
    public boolean turnOffChamber(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.turnOffLight(chamberLocation);
    }

    @PutMapping("/chamber/{chamber}/shutdown/on")
    public boolean shutdownChamberTrue(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.shutdownChamberTrue(chamberLocation);
    }

    @PutMapping("/chamber/{chamber}/shutdown/off")
    public boolean shutdownChamberFalse(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.shutdownChamberFalse(chamberLocation);
    }

    @PutMapping("/chamber/{chamber}/temperature/up")
    public boolean chamberTemperatureUp(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.chamberTemperatureUp(chamberLocation);
    }

    @PutMapping("/chamber/{chamber}/temperature/down")
    public boolean chamberTemperatureDown(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.chamberTemperatureDown(chamberLocation);
    }

    @GetMapping("/chambers")
    public List<ChamberState> getChamberStates() {
        List<ChamberState> chambers = new ArrayList<>();
        chambers.add(upperChamberState);
        chambers.add(lowerChamberState);
        return chambers;
    }

    @GetMapping("/winecooler")
    public OnOffState getWineCoolerState() {
        return this.winCoolerService.getWinCoolerStatus();
    }

    @PutMapping("/winecooler/{state}")
    public String setWineCoolerState(@PathVariable("state") String state) {
        OnOffState newState = OnOffState.valueOf(state.toUpperCase());
        this.winCoolerService.setState(newState);
        return "ok";
    }


}
