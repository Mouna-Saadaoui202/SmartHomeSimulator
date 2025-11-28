/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smarthome;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CentralController {
    private final Home home;
    private final List<AutomationRule> rules = new ArrayList<>();

    public CentralController(Home home) {
        this.home = home;
    }

    // List all devices and their statuses
    public void listAllDevices() {
        System.out.println("\n--- Device Statuses ---");
        for (Room room : home.getRooms()) {
            System.out.println("Room: " + room.getName());
            for (SmartDevice device : room.getDevices()) {
                System.out.println("  " + device.getId() + " (" + device.getName() + "): " + device.getStatus());
            }
        }
    }

    // Add automation rule
    public void addRule(AutomationRule rule) {
        rules.add(rule);
    }

    // Dispatch an event to trigger rules
    public void dispatchEvent(Event event) {
        for (AutomationRule rule : rules) {
            if (rule.getCondition().check(event)) {
                rule.getAction().execute(event);
            }
        }
    }

    // Run scheduled tasks up to a certain time
    public void runSchedulesUpTo(LocalDateTime time) {
        for (Room room : home.getRooms()) {
            for (SmartDevice device : room.getDevices()) {
                if (device instanceof Schedulable schedulable) {
                    // ✅ Fixed: getSchedule() is now declared in Schedulable interface
                    for (ScheduledItem item : schedulable.getSchedule()) {
                        if (!item.getTime().isAfter(time)) {
                            item.getAction().run();
                        }
                    }
                }
            }
        }
    }

    // Find device by ID or throw exception
    public SmartDevice findDeviceOrThrow(String id) throws DeviceNotFoundException {
        return home.findDeviceById(id);
    }

    // Event class for automation rules
    public static class Event {
        public final String type;
        public final SmartDevice source;

        public Event(String type, SmartDevice source) {
            this.type = type;
            this.source = source;
        }
    }
}


