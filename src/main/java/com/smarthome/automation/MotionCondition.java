package com.smarthome.automation;

import com.smarthome.models.Blueprint;
import com.smarthome.models.Sensor;

public class MotionCondition implements Condition {

    private final String targetRoomId;

    public MotionCondition(String targetRoomId) {
        this.targetRoomId = targetRoomId;
    }

    public MotionCondition() {
        this(null);
    }

    @Override
    public boolean evaluate(Blueprint blueprint) {
        for (Sensor sensor : blueprint.getSensors()) {
            if (sensor.getSensorType() == Sensor.SensorType.MOTION) {
                if (targetRoomId != null) {
                    com.smarthome.models.Room r = blueprint.getRoomContaining(sensor);
                    if (r == null || !r.getId().equals(targetRoomId)) continue;
                }
                if ("MOTION DETECTED".equals(sensor.getStatus())) {
                    return true;
                }
            }
        }
        return false;
    }
}
