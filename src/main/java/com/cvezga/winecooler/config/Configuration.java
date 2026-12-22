package com.cvezga.winecooler.config;


import com.cvezga.winecooler.dto.ChamberState;
import com.cvezga.winecooler.enums.ChamberLocation;
import com.cvezga.winecooler.enums.OnOffState;
import com.cvezga.winecooler.service.TemperatureSetpointStore;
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
    @Value("${peltier.turn_off.timeout.minutes:3}")
    private int upperPeltierTurnOffTimeout;
    @Value("${temp.temperature.hysteresis.turn_on:13}")
    private Double upperTemperatureHysteresisTurnOn;
    @Value("${temp.temperature.hysteresis.turn_off:11}")
    private Double upperTemperatureHysteresisTurnOff;

    //Lower chamber
    @Value("${lower_chamber_relay.light:26}")
    private int lowerChamberRelayLight;
    @Value("${lower_chamber_relay.external_fan:5}")
    private int lowerChamberRelayExternalFan;
    @Value("${lower_chamber_relay.internal_fan:6}")
    private int lowerChamberRelayInternalFan;
    @Value("${lower_chamber_relay.peltier:13}")
    private int lowerChamberRelayPeltier;
    @Value("${peltier.turn_off.timeout.minutes:3}")
    private int lowerPeltierTurnOffTimeout;
    @Value("${temp.temperature.hysteresis.turn_on:13}")
    private Double lowerTemperatureHysteresisTurnOn;
    @Value("${temp.temperature.hysteresis.turn_off:11}")
    private Double lowerTemperatureHysteresisTurnOff;
    @Value("${temp.temperature.default:12}")
    private Double lowerTemperatureDefault;
    @Value("${temp.temperature.default:12}")
    private Double upperTemperatureDefault;


    /**
     * Creates the upper chamber state using configured relay assignments, temperature
     * thresholds, default target, and Peltier cooldown duration.
     *
     * @return initialized upper chamber state
     */
    @Bean("upperChamber")
    public ChamberState upperChamber(TemperatureSetpointStore setpointStore) {
        return createChamber("Upper Chamber", ChamberLocation.UPPER,
                upperChamberRelayLight, upperChamberRelayExternalFan, upperChamberRelayInternalFan,
                upperChamberRelayPeltier, upperTemperatureHysteresisTurnOff, upperTemperatureHysteresisTurnOn,
                upperTemperatureDefault, upperPeltierTurnOffTimeout, setpointStore);
    }

    @Bean("lowerChamber")
    public ChamberState lowerChamber(TemperatureSetpointStore setpointStore) {
        return createChamber("Lower Chamber", ChamberLocation.LOWER,
                lowerChamberRelayLight, lowerChamberRelayExternalFan, lowerChamberRelayInternalFan,
                lowerChamberRelayPeltier, lowerTemperatureHysteresisTurnOff, lowerTemperatureHysteresisTurnOn,
                lowerTemperatureDefault, lowerPeltierTurnOffTimeout, setpointStore);
    }

    private ChamberState createChamber(String name, ChamberLocation chamberLocation,
                                       int lightRelay, int externalFanRelay, int internalFanRelay, int peltierRelay,
                                       Double hysteresisTurnOff, Double hysteresisTurnOn, Double configuredDefault,
                                       int peltierTurnOffTimeout, TemperatureSetpointStore setpointStore) {
        Double temperatureDefault = setpointStore.findTemperatureDefault(chamberLocation).orElse(configuredDefault);
        double targetAdjustment = temperatureDefault - configuredDefault;
        return new ChamberState(
                name,
                chamberLocation,
                OnOffState.OFF,
                lightRelay,
                externalFanRelay,
                internalFanRelay,
                peltierRelay,
                hysteresisTurnOff + targetAdjustment,
                hysteresisTurnOn + targetAdjustment,
                temperatureDefault,
                peltierTurnOffTimeout
        );
    }
}
