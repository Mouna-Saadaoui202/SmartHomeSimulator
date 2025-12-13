package com.smarthome;

public class SmartTV extends SmartDevice implements EnergyConsumer {

    private int volume;

    public SmartTV(String name) { 
        super(name); 
        this.volume = 50; 
    }

    public void setVolume(int v) { 
        volume = Math.max(0, Math.min(100, v)); 
    }

    public int getVolume() { 
        return volume; 
    }

    @Override
    public String getDeviceType() { 
        return "Smart TV"; 
    }

    @Override
    public String getDetails() {
        if (!isOn()) return "Status: OFF";
        return "Status: ON\nVolume: " + volume;
    }

    @Override
    public double getCurrentPowerConsumption() {
        return isOn() ? 50 + 0.1 * volume : 0;
    }
}


