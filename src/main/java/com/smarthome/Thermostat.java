/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smarthome;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Thermostat extends SmartDevice implements EnergyConsumer, Schedulable {
    private double temperature;
    private boolean heatingOn;
    private final List<ScheduledItem> schedule = new ArrayList<>();

    public Thermostat(String id, String name, double temp) {
        super(id, name);
        this.temperature = temp;
        this.heatingOn = false;
    }

    public void setTemperature(double t) { this.temperature = t; }

    @Override
    public void turnOn() { heatingOn = true; isOn = true; }

    @Override
    public void turnOff() { heatingOn = false; isOn = false; }

    @Override
    public String getStatus() { return String.format("ON=%s, heating=%s, temp=%.1f°C", isOn, heatingOn, temperature); }

    @Override
    public double getCurrentConsumption() { return heatingOn ? 1500.0 : 0.0; }

    @Override
    public void schedule(LocalDateTime time, Runnable action) { schedule.add(new ScheduledItem(time, action)); }

    @Override
    public List<ScheduledItem> getSchedule() { return Collections.unmodifiableList(schedule); }
}


