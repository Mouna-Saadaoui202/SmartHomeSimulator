package com.smarthome;

public class Alarm extends SmartDevice {

    private boolean armed;
    private boolean triggered;

    public Alarm(String name) {
        super(name);
        this.armed = false;
        this.triggered = false;
    }

    public void arm() {
        armed = true;
    }

    public void disarm() {
        armed = false;
        triggered = false;
        turnOff();
    }

    public boolean isArmed() {
        return armed;
    }

    public void trigger() {
        if (!armed) return;
        triggered = true;
        turnOn();
    }

    public boolean isTriggered() {
        return triggered;
    }

    @Override
    public String getDeviceType() {
        return "Alarm";
    }

    @Override
    public String getDetails() {
        return "Status: " + (isOn() ? "ON" : "OFF") +
               "\nArmed: " + (armed ? "YES" : "NO") +
               "\nTriggered: " + (triggered ? "YES" : "NO");
    }

    @Override
    public String toString() {
        if (!armed) return getName() + " (Disarmed)";
        if (triggered) return getName() + " (TRIGGERED)";
        return getName() + " (Armed)";
    }
}








