/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smarthome;

public abstract class SmartDevice {
    protected String id;
    protected String name;
    protected boolean isOn;

    public SmartDevice(String id, String name) {
        this.id = id;
        this.name = name;
        this.isOn = false;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public abstract void turnOn();
    public abstract void turnOff();
    public abstract String getStatus();
}


