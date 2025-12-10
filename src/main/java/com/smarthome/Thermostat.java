package com.smarthome;

import java.time.LocalDateTime;

public class Thermostat extends SmartDevice implements Schedulable, EnergyConsumer {
    private double temperature;

    public Thermostat(String name, double temperature) {
        super(name);
        this.temperature = temperature;
    }

    public void setTemperature(double t) { temperature = t; }
    public double getTemperature() { return temperature; }

    @Override public String getDeviceType() { return "Thermostat"; }

    @Override
    public String getDetails() {
        if (!isOn()) return "Status: OFF";
        return String.format("Temp: %.1f°C, Status: ON", temperature);
    }

    @Override
    public void scheduleAt(LocalDateTime time) {
        // placeholder for scheduling
        System.out.println(getName() + " scheduled at " + time);
    }

    @Override
    public double getCurrentPowerConsumption() {
        if (!isOn()) return 0.0;
        return 10.0 + 0.7 * temperature; // example consumption model
    }

    @Override
    public String toString() {
        if (!isOn()) return getName() + " (OFF)";
        return String.format("%s (%.1f°C, ON)", getName(), temperature);
    }
}

