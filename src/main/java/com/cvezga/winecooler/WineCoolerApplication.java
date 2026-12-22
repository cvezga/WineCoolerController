package com.cvezga.winecooler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WineCoolerApplication {

    /**
     * Starts the Spring Boot application, including its scheduled control tasks.
     *
     * @param args command-line arguments forwarded to Spring Boot
     */
    public static void main(String[] args) {
        SpringApplication.run(WineCoolerApplication.class, args);
    }

}
