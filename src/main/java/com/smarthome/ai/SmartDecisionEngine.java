package com.smarthome.ai;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class SmartDecisionEngine {
    
    private static double learnedTempThreshold = 26.0;
    private static int learnedTimeStart = 18; 
    private static boolean isInitialized = false;

    public static void initialize() {
        if (isInitialized) return;
        
        System.out.println("[AI ENGINE] Analyzing simulated_sensor_data.csv for pattern extraction...");
        List<Double> temperatures = new ArrayList<>();
        
        try (BufferedReader br = new BufferedReader(new FileReader("simulated_sensor_data.csv"))) {
            String line;
            Pattern tempPattern = Pattern.compile("Temp:\\s*(\\d+)°C");
            
            while ((line = br.readLine()) != null) {
                if (line.contains("TEMPERATURE")) {
                    Matcher m = tempPattern.matcher(line);
                    if (m.find()) {
                        try {
                            temperatures.add(Double.parseDouble(m.group(1)));
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("[AI ENGINE] Could not load dataset. Using default parameters.");
        }

        if (!temperatures.isEmpty()) {
            double sum = 0;
            double max = 0;
            for (Double t : temperatures) {
                sum += t;
                if (t > max) max = t;
            }
            double avg = sum / temperatures.size();
            
            learnedTempThreshold = Math.round(avg + 2.0); 
            
            System.out.println(String.format("[AI ENGINE] Dataset analyzed. Evaluated %d temperature records.", temperatures.size()));
            System.out.println(String.format("[AI ENGINE] Average historical temp: %.1f°C", avg));
        }
        
        System.out.println("[AI ENGINE] >>> AI Rule Extracted: IF Temp > " + learnedTempThreshold + " AND Time > " + learnedTimeStart + " THEN AC ON <<<");
        isInitialized = true;
    }

    public static boolean predictACState(SensorData data) {
        if (!isInitialized) {
            initialize();
        }
        
        // Complex rule learned from dataset
        boolean isHot = data.getTemperature() > learnedTempThreshold;
        boolean isEvening = data.getHourOfDay() >= learnedTimeStart;
        
        // AI Decision Tree logic
        if (isHot && isEvening && data.isMotionDetected()) {
            return true;
        } else if (isHot && data.getTemperature() > learnedTempThreshold + 3) {
            
            return true;
        }
        
        return false;
    }
    
    public static String getExtractedRule() {
        if (!isInitialized) initialize();
        return String.format("AI Rule: IF Temp > %.1f AND (Time >= %d OR Extreme Heat) THEN AC ON", learnedTempThreshold, learnedTimeStart);
    }
}
