/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smarthome;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Light extends SmartDevice implements EnergyConsumer, Schedulable {
    private int brightness;
    private final List<ScheduledItem> schedule = new ArrayList<>();

    public Light(String id, String name, int brightness) {
        super(id, name);
        this.brightness = Math.max(0, Math.min(100, brightness));
    }

    @Override
    public void turnOn() {
        isOn = true;
        if (brightness == 0) brightness = 50;
    }

    @Override
    public void turnOff() { isOn = false; }

    public void setBrightness(int b) { this.brightness = Math.max(0, Math.min(100, b)); }

    @Override
    public String getStatus() { return String.format("ON=%s, brightness=%d", isOn, brightness); }

    @Override
    public double getCurrentConsumption() { return isOn ? 0.5 * brightness : 0.0; }

    @Override
    public void schedule(LocalDateTime time, Runnable action) { schedule.add(new ScheduledItem(time, action)); }

    @Override
    public List<ScheduledItem> getSchedule() { return Collections.unmodifiableList(schedule); }
}

