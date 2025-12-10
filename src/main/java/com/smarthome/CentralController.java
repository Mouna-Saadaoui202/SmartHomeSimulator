package com.smarthome;

import java.util.ArrayList;
import java.util.List;

public class CentralController {
    private final Home home;
    private final List<AutomationRule> rules = new ArrayList<>();

    public CentralController(Home home) { this.home = home; }

    public void addRule(AutomationRule r) { rules.add(r); }

    public void evaluateRules() {
        for (AutomationRule r : rules) r.checkAndExecute(this);
    }

    public List<SmartDevice> listAllDevices() {
        List<SmartDevice> out = new ArrayList<>();
        if (home == null) return out;
        for (Room r : home.getRooms()) out.addAll(r.getDevices());
        return out;
    }

    public double getTotalPowerUsage() {
        return listAllDevices().stream()
                .filter(d -> d instanceof EnergyConsumer)
                .mapToDouble(d -> ((EnergyConsumer) d).getCurrentPowerConsumption())
                .sum();
    }
}



