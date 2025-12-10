package com.smarthome;

import java.util.*;

public class Room {
    private final String id;
    private String name;
    private final List<SmartDevice> devices = new ArrayList<>();

    public Room(String id, String name){ this.id = id; this.name = name; }
    public String getId(){ return id; }
    public String getName(){ return name; }
    public void setName(String name){ this.name = name; }

    public void addDevice(SmartDevice d){ devices.add(d); }
    public boolean removeDevice(String deviceId){ return devices.removeIf(d -> d.getId().equals(deviceId)); }
    public List<SmartDevice> getDevices(){ return Collections.unmodifiableList(devices); }

    public Optional<SmartDevice> findDeviceById(String deviceId){
        return devices.stream().filter(d -> d.getId().equals(deviceId)).findFirst();
    }

    @Override
    public String toString() {
        return getName();
    }
}


