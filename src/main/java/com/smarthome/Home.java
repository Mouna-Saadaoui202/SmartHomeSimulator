/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smarthome;

import java.util.ArrayList;
import java.util.List;

public class Home {
    private final List<Room> rooms = new ArrayList<>();

    public void addRoom(Room room) { rooms.add(room); }
    public void removeRoom(Room room) { rooms.remove(room); }
    public List<Room> getRooms() { return rooms; }

    public SmartDevice findDeviceById(String id) throws DeviceNotFoundException {
        for (Room room : rooms) {
            try { return room.findDeviceById(id); } 
            catch (DeviceNotFoundException ignored) {}
        }
        throw new DeviceNotFoundException("Device with ID " + id + " not found in home");
    }
}

