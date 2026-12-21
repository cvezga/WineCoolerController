package com.cvezga.winecooler.dto;

import com.cvezga.winecooler.enums.OnOffState;
import lombok.Data;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Data
@Component
public class ChamberState {


    public enum ChamberLocation {UPPER, LOWER}

    ;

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
    private Double minTemperature;
    private Double maxTemperature;

    public ChamberState() {
    }

    public ChamberState(String name, ChamberLocation chamberLocation, OnOffState status,
                        int lightRelay, int externalFanRelay, int internalFanRelay, int peltierRelay) {
        this.name = name;
        this.chamberLocation = chamberLocation;
        this.status = status;
        this.lightRelay = lightRelay;
        this.externalFanRelay = externalFanRelay;
        this.internalFanRelay = internalFanRelay;
        this.peltierRelay = peltierRelay;
        this.lightStatus = null;
        this.externalFanStatus = null;
        this.internalFanStatus = null;
        this.peltierStatus = null;
        this.temperature = null;
    }

    public List<Integer> getRelayGpios() {
        List<Integer> list = new ArrayList<>();
        list.add(lightRelay);
        list.add(internalFanRelay);
        list.add(externalFanRelay);
        list.add(peltierRelay);
        return list;
    }

}
