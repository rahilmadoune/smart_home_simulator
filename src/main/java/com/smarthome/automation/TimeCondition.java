package com.smarthome.automation;

import com.smarthome.models.Blueprint;

import java.time.LocalTime;

public class TimeCondition implements Condition {
    private final LocalTime startTime;
    private final LocalTime endTime;

    public TimeCondition(int startHour, int startMinute, int endHour, int endMinute) {
        this.startTime = LocalTime.of(startHour, startMinute);
        this.endTime = LocalTime.of(endHour, endMinute);
    }

    @Override
    public boolean evaluate(Blueprint blueprint) {
        LocalTime now = LocalTime.now();
        if (endTime.isBefore(startTime)) {
            return !now.isBefore(startTime) || !now.isAfter(endTime);
        } else {
            return !now.isBefore(startTime) && !now.isAfter(endTime);
        }
    }
}
