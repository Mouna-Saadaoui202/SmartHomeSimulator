package com.smarthome;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class AutomationRule {
    private final String name;
    private final Predicate<CentralController> condition;
    private final Consumer<CentralController> action;

    public AutomationRule(String name, Predicate<CentralController> condition, Consumer<CentralController> action) {
        this.name = name;
        this.condition = condition;
        this.action = action;
    }

    public void checkAndExecute(CentralController ctrl) {
        try {
            if (condition.test(ctrl)) action.accept(ctrl);
        } catch (Exception ex) {
            System.err.println("Rule error (" + name + "): " + ex.getMessage());
        }
    }

    @Override
    public String toString() { return name; }
}
