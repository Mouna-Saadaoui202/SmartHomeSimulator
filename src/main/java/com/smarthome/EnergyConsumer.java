package com.smarthome;

public interface EnergyConsumer {
    /**
     * Return current power consumption in Watts.
     * Implementations should return 0 when device is off.
     */
    double getCurrentPowerConsumption();
}

