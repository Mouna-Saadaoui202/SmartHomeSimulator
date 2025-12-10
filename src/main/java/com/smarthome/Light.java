package com.smarthome;

public class Light extends SmartDevice implements EnergyConsumer {
    private int brightness; // 0-100

    public Light(String name, int brightness) {
        super(name);
        this.brightness = Math.max(0, Math.min(100, brightness));
    }

    public void setBrightness(int b) { brightness = Math.max(0, Math.min(100, b)); }
    public int getBrightness() { return brightness; }

    @Override public String getDeviceType() { return "Light"; }

    @Override
    public String getDetails() {
        if (!isOn()) return "Status: OFF";
        return "Brightness: " + brightness + "%, Status: ON";
    }

    @Override
    public double getCurrentPowerConsumption() {
        if (!isOn()) return 0.0;
        return 3.0 + 0.15 * brightness; // example consumption model
    }

    @Override
    public String toString() {
        if (!isOn()) return getName() + " (OFF)";
        return getName() + " (" + brightness + "%, ON)";
    }
}

