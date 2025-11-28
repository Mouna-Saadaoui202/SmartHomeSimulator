/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.smarthome;

import java.time.LocalDateTime;
import java.util.List;

public interface Schedulable {
    void schedule(LocalDateTime time, Runnable action);
    List<ScheduledItem> getSchedule();
}

