package com.smarthome;

import java.time.LocalDateTime;

public class Thermostat extends SmartDevice implements Schedulable, EnergyConsumer {

    private double temperature;
    private static final double LIMIT = 25.0;

    public Thermostat(String name, double temperature) {
        super(name);
        this.temperature = temperature;
    }

    public void setTemperature(double temperature) {
        this.temperature = temperature;
    }

    public double getTemperature() {
        return temperature;
    }

    public boolean exceedsLimit() {
        return isOn() && temperature > LIMIT;
    }

    @Override
    public String getDeviceType() {
        return "Thermostat";
    }

    @Override
    public String getDetails() {
        if (!isOn()) return "Status: OFF";
        return String.format("Temperature: %.1f°C (Limit: %.1f°C)", temperature, LIMIT);
    }

    @Override
    public void scheduleAt(LocalDateTime time) {
        System.out.println(getName() + " scheduled at " + time);
    }

    @Override
    public double getCurrentPowerConsumption() {
        if (!isOn()) return 0;
        return 12 + temperature * 0.6;
    }

    @Override
    public String toString() {
        if (!isOn()) return getName() + " (OFF)";
        return String.format("%s (%.1f°C)", getName(), temperature);
    }
}


