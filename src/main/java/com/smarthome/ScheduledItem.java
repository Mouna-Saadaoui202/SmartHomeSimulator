/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.smarthome;

import java.time.LocalDateTime;

public class ScheduledItem {
    private final LocalDateTime time;
    private final Runnable action;

    public ScheduledItem(LocalDateTime time, Runnable action) {
        this.time = time;
        this.action = action;
    }

    public LocalDateTime getTime() { return time; }
    public Runnable getAction() { return action; }
}

