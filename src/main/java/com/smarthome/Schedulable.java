package com.smarthome;

import java.time.LocalDateTime;

public interface Schedulable {
    void scheduleAt(LocalDateTime time);
}

