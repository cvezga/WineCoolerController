
package com.cvezga.winecooler.service;


import java.util.Map;

public interface GpioService {


    /**
     * Activates one configured relay.
     *
     * @param relayNumber relay identifier
     * @return resulting logical relay state
     */
    boolean turnOn(int relayNumber);

    /**
     * Deactivates one configured relay.
     *
     * @param relayNumber relay identifier
     * @return resulting logical relay state
     */
    boolean turnOff(int relayNumber);

    /**
     * Activates every configured relay.
     */
    void turnAllOn();

    /**
     * Deactivates every configured relay.
     */
    void turnAllOff();

    /**
     * Reads the current logical state of one configured relay.
     *
     * @param relayNumber relay identifier
     * @return {@code true} when on, otherwise {@code false}
     */
    boolean getStatus(int relayNumber);

    /**
     * Returns a snapshot of all configured relay states.
     *
     * @return relay states keyed by relay identifier
     */
    Map<Integer, Boolean> getAllStatus();

    //private DigitalOutput getRelay(int relayNumber);

    
    /**
     * Releases resources owned by the GPIO implementation.
     */
    void shutdown();
}
