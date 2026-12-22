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
import java.util.Map;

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

    /**
     * Reads both chamber temperatures in upper-then-lower order.
     *
     * @return the current upper and lower chamber temperatures
     */
    @GetMapping("/temperature")
    public List<Double> temperature() {
        List<Double> list = new ArrayList<>();

        list.add(temperatureReader.getTemperature(ChamberLocation.UPPER));
        list.add(temperatureReader.getTemperature(ChamberLocation.LOWER));

        return list;
    }

    /**
     * Returns the configured minimum and maximum chamber temperature defaults.
     *
     * @return temperature limits keyed by {@code min} and {@code max}
     */
    @GetMapping("/temperature/limits")
    public Map<String, Double> temperatureLimits() {
        return Map.of("min", chamberService.getTemperatureMinimum(), "max", chamberService.getTemperatureMaximum());
    }

    /**
     * Requests that the selected chamber's light be turned on.
     *
     * @param chamber chamber enum name, such as {@code UPPER} or {@code LOWER}
     * @return whether the service reports success
     * @throws IllegalArgumentException if {@code chamber} is not a chamber enum name
     */
    @PutMapping("/chamber/{chamber}/light/on")
    public boolean turnLightOn(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.turnOnLight(chamberLocation);
    }

    /**
     * Requests that the selected chamber's light be turned off.
     *
     * @param chamber chamber enum name, such as {@code UPPER} or {@code LOWER}
     * @return whether the service reports success
     * @throws IllegalArgumentException if {@code chamber} is not a chamber enum name
     */
    @PutMapping("/chamber/{chamber}/light/off")
    public boolean turnLightOff(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.turnOffLight(chamberLocation);
   }

    /**
     * Requests that the selected chamber's cooling components be turned on.
     *
     * @param chamber chamber enum name, such as {@code UPPER} or {@code LOWER}
     * @return whether the service reports success
     * @throws IllegalArgumentException if {@code chamber} is not a chamber enum name
     */
    @PutMapping("/chamber/{chamber}/state/on")
    public boolean turnOnChamber(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.turnOnChamber(chamberLocation);
    }

    /**
     * Handles the chamber state-off endpoint; the current implementation delegates to
     * {@link ChamberService#turnOffLight(ChamberLocation)}.
     *
     * @param chamber chamber enum name, such as {@code UPPER} or {@code LOWER}
     * @return whether the delegated service operation reports success
     * @throws IllegalArgumentException if {@code chamber} is not a chamber enum name
     */
    @PutMapping("/chamber/{chamber}/state/off")
    public boolean turnOffChamber(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.turnOffLight(chamberLocation);
    }

    /**
     * Requests shutdown of the selected chamber.
     *
     * @param chamber chamber enum name, such as {@code UPPER} or {@code LOWER}
     * @return the service result
     * @throws IllegalArgumentException if {@code chamber} is not a chamber enum name
     */
    @PutMapping("/chamber/{chamber}/shutdown/on")
    public boolean shutdownChamberTrue(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.shutdownChamberTrue(chamberLocation);
    }

    /**
     * Clears the shutdown flag for the selected chamber and requests its cooling components
     * to turn on; the service currently returns {@code false} from this operation.
     *
     * @param chamber chamber enum name, such as {@code UPPER} or {@code LOWER}
     * @return the service result
     * @throws IllegalArgumentException if {@code chamber} is not a chamber enum name
     */
    @PutMapping("/chamber/{chamber}/shutdown/off")
    public boolean shutdownChamberFalse(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.shutdownChamberFalse(chamberLocation);
    }

    /**
     * Raises the selected chamber's target and hysteresis thresholds by one degree,
     * subject to the configured global temperature limits.
     *
     * @param chamber chamber enum name, such as {@code UPPER} or {@code LOWER}
     * @return {@code true} if the target changed, otherwise {@code false}
     * @throws IllegalArgumentException if {@code chamber} is not a chamber enum name
     */
    @PutMapping("/chamber/{chamber}/temperature/up")
    public boolean chamberTemperatureUp(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.chamberTemperatureUp(chamberLocation);
    }

    /**
     * Lowers the selected chamber's target and hysteresis thresholds by one degree,
     * subject to the configured global temperature limits.
     *
     * @param chamber chamber enum name, such as {@code UPPER} or {@code LOWER}
     * @return {@code true} if the target changed, otherwise {@code false}
     * @throws IllegalArgumentException if {@code chamber} is not a chamber enum name
     */
    @PutMapping("/chamber/{chamber}/temperature/down")
    public boolean chamberTemperatureDown(@PathVariable String chamber) {
        ChamberLocation chamberLocation = ChamberLocation.valueOf(chamber);

        return chamberService.chamberTemperatureDown(chamberLocation);
    }

    /**
     * Returns the live state objects for the upper and lower chambers.
     *
     * @return chamber states in upper-then-lower order
     */
    @GetMapping("/chambers")
    public List<ChamberState> getChamberStates() {
        List<ChamberState> chambers = new ArrayList<>();
        chambers.add(upperChamberState);
        chambers.add(lowerChamberState);
        return chambers;
    }

    /**
     * Returns the wine cooler's configured on/off state.
     *
     * @return current wine cooler state
     */
    @GetMapping("/winecooler")
    public OnOffState getWineCoolerState() {
        return this.winCoolerService.getWinCoolerStatus();
    }

    /**
     * Updates the wine cooler's logical state from a case-insensitive enum name.
     *
     * @param state requested {@link OnOffState} name
     * @return {@code ok} after the state is set
     * @throws IllegalArgumentException if {@code state} is not {@code ON} or {@code OFF}
     */
    @PutMapping("/winecooler/{state}")
    public String setWineCoolerState(@PathVariable("state") String state) {
        OnOffState newState = OnOffState.valueOf(state.toUpperCase());
        this.winCoolerService.setState(newState);
        return "ok";
    }


}
