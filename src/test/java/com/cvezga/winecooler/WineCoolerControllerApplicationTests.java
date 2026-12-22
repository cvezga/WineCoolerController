package com.cvezga.winecooler;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = {
        "winecooler.gpio.mode=emulated",
        "spring.datasource.url=jdbc:h2:mem:application-test;DB_CLOSE_DELAY=-1"
})
class WineCoolerControllerApplicationTests {

    @Test
    void contextLoads() {
    }

}
