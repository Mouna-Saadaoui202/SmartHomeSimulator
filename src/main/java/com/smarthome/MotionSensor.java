/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smarthome;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MotionSensor extends SmartDevice implements Schedulable {
    private boolean motionDetected;
    private final List<ScheduledItem> schedule = new ArrayList<>();

    public MotionSensor(String id, String name) { super(id, name); this.motionDetected = false; }

    public void detectMotion() { motionDetected = true; System.out.println("Motion detected by " + id); }
    public void resetMotion() { motionDetected = false; }
    public boolean isMotionDetected() { return motionDetected; }

    @Override
    public void turnOn() { isOn = true; }
    @Override
    public void turnOff() { isOn = false; }

    @Override
    public String getStatus() { return String.format("ON=%s, motionDetected=%s", isOn, motionDetected); }

    @Override
    public void schedule(LocalDateTime time, Runnable action) { schedule.add(new ScheduledItem(time, action)); }

    @Override
    public List<ScheduledItem> getSchedule() { return Collections.unmodifiableList(schedule); }
}

