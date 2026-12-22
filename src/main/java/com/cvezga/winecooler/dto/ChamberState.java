package com.cvezga.winecooler.dto;

import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.enums.OnOffState;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Data
@Component
public class ChamberState {


    private String name;
    private ChamberLocation chamberLocation;
    private int lightRelay;
    private int externalFanRelay;
    private int internalFanRelay;
    private int peltierRelay;

    private OnOffState status;
    private OnOffState lightStatus;
    private OnOffState externalFanStatus;
    private OnOffState internalFanStatus;
    private OnOffState peltierStatus;
    private Double temperature;
    private Double temperatureDefault;
    private Double minTemperature;
    private Double maxTemperature;

    private Long peltierTurnOffTimeout;
    private Long peltierTurnOffTimestamp;

    private boolean shutdown = false;

    public ChamberState() {
    }

    public ChamberState(String name, ChamberLocation chamberLocation, OnOffState status,
                        int lightRelay, int externalFanRelay, int internalFanRelay, int peltierRelay,
                        Double minTemperature, Double maxTemperature, Double temperatureDefault,
                        int peltierTurnOffTimeout) {
        this.name = name;
        this.chamberLocation = chamberLocation;
        this.status = status;
        this.lightRelay = lightRelay;
        this.externalFanRelay = externalFanRelay;
        this.internalFanRelay = internalFanRelay;
        this.peltierRelay = peltierRelay;
        this.lightStatus = OnOffState.OFF;
        this.externalFanStatus = OnOffState.OFF;
        this.internalFanStatus = OnOffState.OFF;
        this.peltierStatus = OnOffState.OFF;
        this.peltierTurnOffTimeout = (long) peltierTurnOffTimeout * 60_000;
        this.temperatureDefault = temperatureDefault;
        this.minTemperature = minTemperature;
        this.maxTemperature = maxTemperature;
        this.temperature = null;
    }

    /**
     * Returns the configured relay pin numbers used by this chamber.
     *
     * @return relay GPIO numbers in light, internal fan, external fan, and Peltier order
     */
    public List<Integer> getRelayGpios() {
        List<Integer> list = new ArrayList<>();
        list.add(lightRelay);
        list.add(internalFanRelay);
        list.add(externalFanRelay);
        list.add(peltierRelay);
        return list;
    }

}
