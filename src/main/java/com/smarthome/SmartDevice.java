package com.smarthome;

public abstract class SmartDevice {
    private static long NEXT_ID = 1;
    private final String id;
    private final String name;
    private boolean on;

    public SmartDevice(String name) {
        this.id = "d" + (NEXT_ID++);
        this.name = name;
        this.on = false;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public boolean isOn() { return on; }
    public void setOn(boolean on) { this.on = on; }

    public void turnOn() { setOn(true); }
    public void turnOff() { setOn(false); }

    public abstract String getDeviceType();
    public abstract String getDetails();

    @Override
    public String toString() {
        return name + (isOn() ? " (ON)" : " (OFF)");
    }
}



