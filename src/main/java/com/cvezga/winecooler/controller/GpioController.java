package com.cvezga.winecooler.controller;


import com.cvezga.winecooler.service.GpioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;


@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/v1")
public class GpioController {

    private final GpioService gpioService;

    public GpioController(GpioService gpioService) {
        this.gpioService = gpioService;
    }

    @GetMapping("/gpio/{relay}/on")
    public String turnOn(@PathVariable int relay) {
        gpioService.turnOn(relay);
        return "GPIO 26 ON";
    }

    @GetMapping("/gpio/{relay}/off")
    public String turnOff(@PathVariable int relay) {
        gpioService.turnOff(relay);
        return "GPIO 26 OFF";
    }

    @GetMapping("/gpio/{relay}/status")
    public String status(@PathVariable int relay) {
        return gpioService.getStatus(relay) ? "ON" : "OFF";
    }

    @GetMapping("/gpio/status")
    public Map<Integer, Boolean> allStatus() {
        return gpioService.getAllStatus();
    }
}