/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smarthome;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SmartTV extends SmartDevice implements EnergyConsumer, Schedulable {
    private int volume;
    private String channel;
    private final List<ScheduledItem> schedule = new ArrayList<>();

    public SmartTV(String id, String name) {
        super(id, name);
        this.volume = 20;
        this.channel = "1";
    }

    public void setVolume(int volume) { this.volume = Math.max(0, Math.min(100, volume)); }
    public void setChannel(String channel) { this.channel = channel; }

    @Override
    public void turnOn() { isOn = true; }
    @Override
    public void turnOff() { isOn = false; }

    @Override
    public String getStatus() { return String.format("ON=%s, channel=%s, volume=%d", isOn, channel, volume); }

    @Override
    public double getCurrentConsumption() { return isOn ? 100.0 : 0.0; }

    @Override
    public void schedule(LocalDateTime time, Runnable action) { schedule.add(new ScheduledItem(time, action)); }

    @Override
    public List<ScheduledItem> getSchedule() { return Collections.unmodifiableList(schedule); }
}

