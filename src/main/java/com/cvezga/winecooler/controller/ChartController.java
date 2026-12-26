package com.cvezga.winecooler.controller;

import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.service.ChartService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Map;

@org.springframework.web.bind.annotation.RestController
@RequestMapping("/api/v1/chart")
public class ChartController {

    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm")
            .withResolverStyle(ResolverStyle.STRICT);
    private static final Duration MINIMUM_RANGE = Duration.ofHours(1);

    private final ChartService chartService;

    public ChartController(ChartService chartService) {
        this.chartService = chartService;
    }

    /**
     * Returns temperature and relay history for both chambers within the requested range.
     * When neither bound is supplied, the range defaults to the previous day;
     * otherwise both bounds must use {@code yyyy-MM-dd HH:mm} and span at least one hour.
     *
     * @param start inclusive range start, or {@code null} when no range is specified
     * @param end inclusive range end, or {@code null} when no range is specified
     * @return temperature histories keyed by {@code upper} and {@code lower}, with relay histories under {@code relayStates}
     * @throws ResponseStatusException if only one bound is provided, either bound is invalid,
     *                                  or the range is reversed or shorter than one hour
     */
    @GetMapping
    public Map<String, Object> getTemperatureHistory(
            @RequestParam(required = false) String start,
            @RequestParam(required = false) String end) {
        LocalDateTime rangeStart;
        LocalDateTime rangeEnd;
        if (start == null && end == null) {
            rangeEnd = LocalDateTime.now();
            rangeStart = rangeEnd.minusDays(1);
        } else if (start == null || end == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Both start and end are required");
        } else {
            try {
                rangeStart = LocalDateTime.parse(start, DATE_TIME_FORMATTER);
                rangeEnd = LocalDateTime.parse(end, DATE_TIME_FORMATTER);
            } catch (DateTimeParseException exception) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Dates must use the format yyyy-MM-dd HH:mm", exception);
            }
        }

        if (rangeEnd.isBefore(rangeStart) || Duration.between(rangeStart, rangeEnd).compareTo(MINIMUM_RANGE) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "The date range must be at least one hour and end after it starts");
        }

        return Map.of(
                "upper", chartService.getTemperatureEntries(ChamberLocation.UPPER, rangeStart, rangeEnd),
                "lower", chartService.getTemperatureEntries(ChamberLocation.LOWER, rangeStart, rangeEnd),
                "relayStates", Map.of(
                        "upper", chartService.getRelayStateEntries(ChamberLocation.UPPER, rangeStart, rangeEnd),
                        "lower", chartService.getRelayStateEntries(ChamberLocation.LOWER, rangeStart, rangeEnd)
                )
        );
    }
}