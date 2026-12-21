
package com.cvezga.winecooler.service;


import java.util.Map;

public interface GpioService {


    boolean turnOn(int relayNumber);

    boolean turnOff(int relayNumber);

    void turnAllOn();

    void turnAllOff();

    boolean getStatus(int relayNumber);

    Map<Integer, Boolean> getAllStatus();

    //private DigitalOutput getRelay(int relayNumber);

    
    void shutdown();
}
