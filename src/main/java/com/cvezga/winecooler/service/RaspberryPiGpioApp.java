package com.cvezga.winecooler.service;

import com.pi4j.Pi4J;
import com.pi4j.io.gpio.digital.DigitalInput;
import com.pi4j.io.gpio.digital.DigitalOutput;
import com.pi4j.io.gpio.digital.DigitalState;
import com.pi4j.io.gpio.digital.PullResistance;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.CountDownLatch;

public class RaspberryPiGpioApp {

    private static final Logger logger = LogManager.getLogger(RaspberryPiGpioApp.class);

    private static final int RELAY_GPIO = 17;
    private static final int BUTTON_GPIO = 22;

    /**
     * Runs a standalone Pi4J example that follows a physical button to switch a relay,
     * then releases the GPIO context when interrupted.
     *
     * @param args unused command-line arguments
     * @throws Exception if GPIO setup fails or the waiting thread is interrupted
     */
    public static void main(String[] args) throws Exception {
        var pi4j = Pi4J.newAutoContext();

        try {
            var relayConfig = DigitalOutput.newConfigBuilder(pi4j)
                    .id("relay")
                    .name("Relay output")
                    .bcm(17)
                    .initial(DigitalState.LOW)
                    .shutdown(DigitalState.LOW);

            DigitalOutput relay = pi4j.create(relayConfig);

            var buttonConfig = DigitalInput.newConfigBuilder(pi4j)
                    .id("button")
                    .name("Button input")
                    .bcm(22)
                    .pull(PullResistance.PULL_DOWN)
                    .debounce(20_000L);

            DigitalInput button = pi4j.create(buttonConfig);

            button.addListener(event -> {
                if (event.state() == DigitalState.HIGH) {
                    relay.high();
                    logger.info("Button pressed - relay ON");
                } else {
                    relay.low();
                    logger.info("Button released - relay OFF");
                }
            });

            logger.info("GPIO application running.");

            // Keep the application alive until interrupted.
            new CountDownLatch(1).await();

        } finally {
            pi4j.shutdown();
        }
    }
}