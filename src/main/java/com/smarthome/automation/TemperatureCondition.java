package com.smarthome.automation;

import com.smarthome.models.Blueprint;
import com.smarthome.models.Sensor;

public class TemperatureCondition implements Condition {
    private final int thresholdCelsius;
    private final boolean requireGreaterThan;
    private final String targetRoomId;

    public TemperatureCondition(int thresholdCelsius, boolean requireGreaterThan, String targetRoomId) {
        this.thresholdCelsius = thresholdCelsius;
        this.requireGreaterThan = requireGreaterThan;
        this.targetRoomId = targetRoomId;
    }

    public TemperatureCondition(int thresholdCelsius, boolean requireGreaterThan) {
        this(thresholdCelsius, requireGreaterThan, null);
    }

    @Override
    public boolean evaluate(Blueprint blueprint) {
        for (Sensor sensor : blueprint.getSensors()) {
            if (sensor.getSensorType() == Sensor.SensorType.TEMPERATURE) {
                if (targetRoomId != null) {
                    com.smarthome.models.Room r = blueprint.getRoomContaining(sensor);
                    if (r == null || !r.getId().equals(targetRoomId)) continue;
                }
                String status = sensor.getStatus();
                if (status != null && status.startsWith("Temp: ")) {
                    // example status: "Temp: 25°C"
                    try {
                        String valStr = status.replaceAll("[^0-9]", "");
                        int temp = Integer.parseInt(valStr);
                        if (requireGreaterThan && temp > thresholdCelsius) return true;
                        if (!requireGreaterThan && temp <= thresholdCelsius) return true;
                    } catch (NumberFormatException ignored) {}
                }
            }
        }
        return false;
    }
}
