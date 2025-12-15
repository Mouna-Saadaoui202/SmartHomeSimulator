package com.smarthome;

public abstract class SmartDevice {

    private static long NEXT_ID = 1;

    private final String id;
    private final String name;
    private boolean on;

    public SmartDevice(String name) {
        this.id = "D-" + NEXT_ID++;
        this.name = name;
        this.on = false;
    }

    // ---------- Basic getters ----------
    public String getId() { 
        return id; 
    }

    public String getName() { 
        return name; 
    }

    // ---------- Power control ----------
    public void turnOn() { 
        this.on = true; 
    }

    public void turnOff() { 
        this.on = false; 
    }

    public boolean isOn() { 
        return on; 
    }

    
    public String getStatus() {
        return on ? "ON" : "OFF";
    }

    // ---------- Abstract methods ----------
    public abstract String getDeviceType();
    public abstract String getDetails();

 
    @Override
    public String toString() {
        return name + " [" + getDeviceType() + " - " + getStatus() + "]";
    }
}




