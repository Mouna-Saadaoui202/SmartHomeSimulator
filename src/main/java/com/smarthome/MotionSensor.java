package com.smarthome;

public class MotionSensor extends SmartDevice {
    private boolean motionDetected;

    public MotionSensor(String name) {
        super(name);
        this.motionDetected = false;
    }

    public boolean isMotionDetected() { return motionDetected; }
    public void detectMotion() { motionDetected = true; }
    public void reset() { motionDetected = false; }

    @Override public String getDeviceType() { return "MotionSensor"; }

    @Override
    public String getDetails() {
        return "Motion: " + (motionDetected ? "YES" : "NO") + ", Status: " + (isOn() ? "ON" : "OFF");
    }

    @Override
    public String toString() {
        return getName() + " (" + (motionDetected ? "Motion" : "No motion") + ")";
    }
}
