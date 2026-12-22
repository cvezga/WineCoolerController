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

    /**
     * Turns on the requested relay.
     *
     * @param relay relay number to activate
     * @return the endpoint's fixed confirmation message
     */
    @GetMapping("/gpio/{relay}/on")
    public String turnOn(@PathVariable int relay) {
        gpioService.turnOn(relay);
        return "GPIO 26 ON";
    }

    /**
     * Turns off the requested relay.
     *
     * @param relay relay number to deactivate
     * @return the endpoint's fixed confirmation message
     */
    @GetMapping("/gpio/{relay}/off")
    public String turnOff(@PathVariable int relay) {
        gpioService.turnOff(relay);
        return "GPIO 26 OFF";
    }

    /**
     * Reports whether the requested relay is currently on.
     *
     * @param relay relay number to inspect
     * @return {@code ON} or {@code OFF}
     */
    @GetMapping("/gpio/{relay}/status")
    public String status(@PathVariable int relay) {
        return gpioService.getStatus(relay) ? "ON" : "OFF";
    }

    /**
     * Returns the current logical state of every configured relay.
     *
     * @return a map from relay number to its on/off state
     */
    @GetMapping("/gpio/status")
    public Map<Integer, Boolean> allStatus() {
        return gpioService.getAllStatus();
    }
}