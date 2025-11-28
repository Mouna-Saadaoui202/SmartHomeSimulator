/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smarthome;

import java.util.ArrayList;
import java.util.List;

public class Room {
    private String name;
    private final List<SmartDevice> devices = new ArrayList<>();

    public Room(String name) { this.name = name; }
    public void addDevice(SmartDevice device) { devices.add(device); }
    public void removeDevice(SmartDevice device) { devices.remove(device); }
    public List<SmartDevice> getDevices() { return devices; }
    public String getName() { return name; }

    public SmartDevice findDeviceById(String id) throws DeviceNotFoundException {
        for (SmartDevice device : devices) {
            if (device.getId().equals(id)) return device;
        }
        throw new DeviceNotFoundException("Device with ID " + id + " not found in room " + name);
    }
}

