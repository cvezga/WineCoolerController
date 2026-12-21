package com.cvezga.winecooler.config;


import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.enums.OnOffState;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;

@org.springframework.context.annotation.Configuration
public class Configuration {

    //Upper chamber
    @Value("${upper_chamber_relay.light:26}")
    private int upperChamberRelayLight;
    @Value("${upper_chamber_relay.external_fan:5}")
    private int upperChamberRelayExternalFan;
    @Value("${upper_chamber_relay.internal_fan:6}")
    private int upperChamberRelayInternalFan;
    @Value("${upper_chamber_relay.peltier:13}")
    private int upperChamberRelayPeltier;

    //Lower chamber
    @Value("${lower_chamber_relay.light:26}")
    private int lowerChamberRelayLight;
    @Value("${lower_chamber_relay.external_fan:5}")
    private int lowerChamberRelayExternalFan;
    @Value("${lower_chamber_relay.internal_fan:6}")
    private int lowerChamberRelayInternalFan;
    @Value("${lower_chamber_relay.peltier:13}")
    private int lowerChamberRelayPeltier;


    @Bean("upperChamber")
    public ChamberState upperChamber() {
        return new ChamberState(
                "Upper Chamber",
                ChamberLocation.UPPER,
                OnOffState.OFF,
                upperChamberRelayLight,
                upperChamberRelayExternalFan,
                upperChamberRelayInternalFan,
                upperChamberRelayPeltier
        );
    }

    @Bean("lowerChamber")
    public ChamberState lowerChamber() {
        return new ChamberState(
                "Lower Chamber",
                ChamberLocation.LOWER,
                OnOffState.OFF,
                lowerChamberRelayLight,
                lowerChamberRelayExternalFan,
                lowerChamberRelayInternalFan,
                lowerChamberRelayPeltier
        );
    }
}
