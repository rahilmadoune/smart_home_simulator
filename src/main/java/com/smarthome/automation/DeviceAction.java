package com.smarthome.automation;

import com.smarthome.models.Blueprint;
import com.smarthome.models.SmartDevice;

public class DeviceAction implements Action {
    private final SmartDevice.DeviceType targetDeviceType;
    private final boolean turnOn;
    private final String targetRoomId;

    public DeviceAction(SmartDevice.DeviceType targetDeviceType, boolean turnOn, String targetRoomId) {
        this.targetDeviceType = targetDeviceType;
        this.turnOn = turnOn;
        this.targetRoomId = targetRoomId;
    }

    public DeviceAction(SmartDevice.DeviceType targetDeviceType, boolean turnOn) {
        this(targetDeviceType, turnOn, null);
    }

    public SmartDevice.DeviceType getTargetDeviceType() { return targetDeviceType; }

    @Override
    public void execute(Blueprint blueprint, boolean conditionMatched) {
        boolean finalState = conditionMatched ? turnOn : !turnOn;
        for (SmartDevice device : blueprint.getDevices()) {
            if (device.getDeviceType() == targetDeviceType) {
                if (targetRoomId != null) {
                    com.smarthome.models.Room r = blueprint.getRoomContaining(device);
                    if (r == null || !r.getId().equals(targetRoomId)) continue;
                }
                
                if (device.isOn() != finalState) {
                    device.setOn(finalState);
                    String state = finalState ? "ON" : "OFF";
                    System.out.println("  -> Set " + targetDeviceType.displayName + " to " + state);
                }
            }
        }
    }
}
