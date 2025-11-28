/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smarthome;

@FunctionalInterface
interface RuleCondition { boolean check(CentralController.Event event); }

@FunctionalInterface
interface RuleAction { void execute(CentralController.Event event); }

public class AutomationRule {
    private final String name;
    private final RuleCondition condition;
    private final RuleAction action;

    public AutomationRule(String name, RuleCondition condition, RuleAction action) {
        this.name = name;
        this.condition = condition;
        this.action = action;
    }

    public String getName() { return name; }
    public RuleCondition getCondition() { return condition; }
    public RuleAction getAction() { return action; }
}


