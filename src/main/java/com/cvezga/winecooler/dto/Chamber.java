package com.cvezga.winecooler.dto;

import com.cvezga.winecooler.enums.Status;
import com.cvezga.winecooler.service.ChamberService;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;

@Data
public class Chamber {

    public enum ChamberLocation {UPPER, LOWER}

    ;

    private String name;
    private ChamberLocation chamberLocation;
    private Status status;
    private int lightRelay;
    private int externalFanRelay;
    private int internalFanRelay;
    private int peltierRelay;
    private Status lightStatus;
    private Status externalFanStatus;
    private Status internalFanStatus;
    private Status peltierStatus;
    private Double temperature;
    private Double minTemperature;
    private Double maxTemperature;

    public Chamber(String name, Status status, int lightRelay, int externalFanRelay, int internalFanRelay, int peltierRelay) {
        this.name = name;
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

}
