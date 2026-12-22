package com.cvezga.winecooler.service;

import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.enums.OnOffState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChamberServiceTest {

    private ChamberService chamberService;
    private ChamberState upperChamber;
    private ChamberState lowerChamber;

    @BeforeEach
    void setUp() {
        upperChamber = chamber(ChamberLocation.UPPER, 12.0);
        lowerChamber = chamber(ChamberLocation.LOWER, 12.0);
        chamberService = new ChamberService(null, upperChamber, lowerChamber);
        ReflectionTestUtils.setField(chamberService, "temperatureMinimum", 6.0);
        ReflectionTestUtils.setField(chamberService, "temperatureMaximum", 19.0);
    }

    @Test
    void doesNotDecreaseUpperSetpointBelowConfiguredMinimum() {
        upperChamber.setTemperatureDefault(6.0);
        upperChamber.setMinTemperature(5.0);
        upperChamber.setMaxTemperature(7.0);

        assertFalse(chamberService.chamberTemperatureDown(ChamberLocation.UPPER));
        assertFalse(chamberService.chamberTemperatureDown(ChamberLocation.UPPER));

        assertEquals(6.0, upperChamber.getTemperatureDefault());
        assertEquals(5.0, upperChamber.getMinTemperature());
        assertEquals(7.0, upperChamber.getMaxTemperature());
    }

    @Test
    void doesNotIncreaseLowerSetpointAboveConfiguredMaximum() {
        lowerChamber.setTemperatureDefault(19.0);
        lowerChamber.setMinTemperature(18.0);
        lowerChamber.setMaxTemperature(20.0);

        assertFalse(chamberService.chamberTemperatureUp(ChamberLocation.LOWER));
        assertFalse(chamberService.chamberTemperatureUp(ChamberLocation.LOWER));

        assertEquals(19.0, lowerChamber.getTemperatureDefault());
        assertEquals(18.0, lowerChamber.getMinTemperature());
        assertEquals(20.0, lowerChamber.getMaxTemperature());
    }

    @Test
    void clampsFractionalStepsToBoundsAndPreservesHysteresisOffsets() {
        upperChamber.setTemperatureDefault(18.5);
        upperChamber.setMinTemperature(17.5);
        upperChamber.setMaxTemperature(19.5);
        lowerChamber.setTemperatureDefault(6.5);
        lowerChamber.setMinTemperature(5.5);
        lowerChamber.setMaxTemperature(7.5);

        assertTrue(chamberService.chamberTemperatureUp(ChamberLocation.UPPER));
        assertTrue(chamberService.chamberTemperatureDown(ChamberLocation.LOWER));

        assertEquals(19.0, upperChamber.getTemperatureDefault());
        assertEquals(18.0, upperChamber.getMinTemperature());
        assertEquals(20.0, upperChamber.getMaxTemperature());
        assertEquals(6.0, lowerChamber.getTemperatureDefault());
        assertEquals(5.0, lowerChamber.getMinTemperature());
        assertEquals(7.0, lowerChamber.getMaxTemperature());
    }

    @Test
    void appliesCustomConfiguredBounds() {
        ReflectionTestUtils.setField(chamberService, "temperatureMinimum", 8.0);
        ReflectionTestUtils.setField(chamberService, "temperatureMaximum", 18.0);
        upperChamber.setTemperatureDefault(18.0);
        lowerChamber.setTemperatureDefault(8.0);

        assertFalse(chamberService.chamberTemperatureUp(ChamberLocation.UPPER));
        assertFalse(chamberService.chamberTemperatureDown(ChamberLocation.LOWER));
        assertEquals(18.0, upperChamber.getTemperatureDefault());
        assertEquals(8.0, lowerChamber.getTemperatureDefault());
    }

    @Test
    void concurrentRequestsCannotIncreasePastMaximum() throws Exception {
        upperChamber.setTemperatureDefault(18.0);
        upperChamber.setMinTemperature(17.0);
        upperChamber.setMaxTemperature(19.0);

        try (ExecutorService executor = Executors.newFixedThreadPool(2)) {
            Future<Boolean> first = executor.submit(() -> chamberService.chamberTemperatureUp(ChamberLocation.UPPER));
            Future<Boolean> second = executor.submit(() -> chamberService.chamberTemperatureUp(ChamberLocation.UPPER));

            assertEquals(1, (first.get() ? 1 : 0) + (second.get() ? 1 : 0));
        }

        assertEquals(19.0, upperChamber.getTemperatureDefault());
        assertEquals(18.0, upperChamber.getMinTemperature());
        assertEquals(20.0, upperChamber.getMaxTemperature());
    }

    private ChamberState chamber(ChamberLocation location, Double temperatureDefault) {
        ChamberState chamber = new ChamberState("Test", location, OnOffState.OFF,
                0, 0, 0, 0, 11.0, 13.0, temperatureDefault, 3);
        chamber.setMinTemperature(temperatureDefault - 1);
        chamber.setMaxTemperature(temperatureDefault + 1);
        return chamber;
    }
}