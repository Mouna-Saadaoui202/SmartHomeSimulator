/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smarthome;

import java.time.LocalDateTime;

public class SmartHomeSimulatorDemo {
    public static void main(String[] args) {
        try {
            Home home = new Home();
            Room living = new Room("LivingRoom");
            Room hallway = new Room("Hallway");
            home.addRoom(living);
            home.addRoom(hallway);

            Light l1 = new Light("light-001", "CeilingLight", 70);
            Light l2 = new Light("light-002", "HallLight", 30);
            Thermostat t1 = new Thermostat("thermo-001", "MainThermostat", 21.5);
            SmartTV tv1 = new SmartTV("tv-001", "LivingTV");
            MotionSensor ms1 = new MotionSensor("sensor-001", "HallMotion");

            living.addDevice(l1);
            living.addDevice(tv1);
            living.addDevice(t1);
            hallway.addDevice(l2);
            hallway.addDevice(ms1);

            // 4️⃣ Create central controller
            CentralController controller = new CentralController(home);

            // 5️⃣ Add automation rule: motion -> turn on hall light
            AutomationRule motionRule = new AutomationRule(
                "HallMotionTurnsOnHallLight",
                (CentralController.Event e) -> "MOTION_DETECTED".equals(e.type) && e.source.getId().equals(ms1.getId()),
                (CentralController.Event e) -> {
                    try {
                        SmartDevice d = controller.findDeviceOrThrow("light-002");
                        d.turnOn();
                        System.out.println("Action: turned on " + d.getId());
                    } catch (DeviceNotFoundException ex) {
                        System.err.println("Action failed: " + ex.getMessage());
                    }
                }
            );
            controller.addRule(motionRule);

            // 6️⃣ Schedule tasks
            LocalDateTime tomorrow6am = LocalDateTime.now().plusDays(1).withHour(6).withMinute(0).withSecond(0).withNano(0);
            t1.schedule(tomorrow6am, () -> {
                t1.turnOn();
                System.out.println("Scheduled: Thermostat turned on");
            });

            LocalDateTime tonight11pm = LocalDateTime.now().withHour(23).withMinute(0).withSecond(0).withNano(0);
            l1.schedule(tonight11pm, () -> {
                l1.setBrightness(20);
                System.out.println("Scheduled: Living light dimmed");
            });

            // 7️⃣ List initial device statuses
            controller.listAllDevices();

            // 8️⃣ Simulate motion
            System.out.println("\n--- Simulate motion ---");
            ms1.detectMotion();
            CentralController.Event motionEvent = new CentralController.Event("MOTION_DETECTED", ms1);
            controller.dispatchEvent(motionEvent);

            // 9️⃣ List device statuses after event
            controller.listAllDevices();

            // 10️⃣ Run scheduled tasks up to tomorrow 7am
            System.out.println("\n--- Running schedules up to tomorrow 7 AM ---");
            controller.runSchedulesUpTo(LocalDateTime.now().plusDays(1).withHour(7));

            // 11️⃣ Calculate total energy consumption
            double totalConsumption = 0.0;
            for (Room r : home.getRooms()) {
                for (SmartDevice d : r.getDevices()) {
                    if (d instanceof EnergyConsumer ec) {
                        totalConsumption += ec.getCurrentConsumption();
                    }
                }
            }
            System.out.printf("\nTotal current consumption: %.2f units\n", totalConsumption);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
