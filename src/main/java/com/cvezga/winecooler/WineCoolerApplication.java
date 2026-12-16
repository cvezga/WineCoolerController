package com.cvezga.winecooler;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class WineCoolerApplication {

    public static void main(String[] args) {
        SpringApplication.run(WineCoolerApplication.class, args);
    }

}
