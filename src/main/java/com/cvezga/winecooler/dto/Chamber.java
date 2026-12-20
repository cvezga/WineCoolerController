package com.cvezga.winecooler.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.springframework.beans.factory.annotation.Value;

@Data
@AllArgsConstructor
public class Chamber {

    public Double getMaxTemperature() {
    }

    public Double getMinTemperature() {
    }

    public enum Status {ON, OFF}

    ;

    private String name;
    private Status status;
    private int lightRelay;
    private int externalFanRelay;
    private int internalFanRelay;
    private int peltierRelay;

}
