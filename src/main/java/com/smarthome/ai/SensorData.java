package com.smarthome.ai;

public class SensorData {
    private double temperature;
    private int hourOfDay;
    private boolean motionDetected;

    public SensorData(double temperature, int hourOfDay, boolean motionDetected) {
        this.temperature = temperature;
        this.hourOfDay = hourOfDay;
        this.motionDetected = motionDetected;
    }

    public double getTemperature() {
        return temperature;
    }

    public int getHourOfDay() {
        return hourOfDay;
    }

    public boolean isMotionDetected() {
        return motionDetected;
    }
}
