package com.smarthome.utils;

import com.smarthome.automation.AutomationRule;
import com.smarthome.models.Blueprint;
import com.smarthome.models.Sensor;
import com.smarthome.models.SmartDevice;
import javafx.application.Platform;
import javafx.scene.control.Label;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class SimulationManager {
    private static ScheduledExecutorService executorService;
    private static boolean isRunning = false;
    private static ConcurrentLinkedQueue<String> dataQueue = new ConcurrentLinkedQueue<>();
    private static final List<AutomationRule> rules = new CopyOnWriteArrayList<>();

    // --- Automation rule management ---

    public static List<AutomationRule> getRules() { return rules; }

    public static void addRule(AutomationRule rule) {
        rules.add(rule);
        notifyRuleChange();
    }

    public static void removeRule(AutomationRule rule) {
        rules.remove(rule);
        notifyRuleChange();
    }

    /** Refresh the "has active rule" indicator on every device based on current rules. */
    public static void notifyRuleChange() {
        // No blueprint context here, so this simply exists as a hook other UI
        // components (like RuleManagerDialog) call after toggling/removing a rule.
        // Per-device indicators are refreshed each simulation tick in startSimulation().
    }

    private static void refreshDeviceIndicators(Blueprint blueprint) {
        for (SmartDevice device : blueprint.getDevices()) {
            StringBuilder tooltip = new StringBuilder();
            boolean active = false;
            for (AutomationRule rule : rules) {
                if (!rule.isActive()) continue;
                if (rule.getAction() instanceof com.smarthome.automation.DeviceAction da
                        && da.getTargetDeviceType() == device.getDeviceType()) {
                    active = true;
                    if (tooltip.length() > 0) tooltip.append("\n");
                    tooltip.append("⚡ ").append(rule.getName());
                }
            }
            device.setHasActiveRule(active);
            device.setActiveRulesTooltip(active ? tooltip.toString() : "No automation rules");
        }
    }

    public static void toggleSimulation(Blueprint blueprint, Label statusLabel) {
        if (isRunning) {
            stopSimulation(statusLabel);
        } else {
            startSimulation(blueprint, statusLabel);
        }
    }

    private static void startSimulation(Blueprint blueprint, Label statusLabel) {
        // Pool size based on number of sensors + 1 reporter
        int poolSize = Math.max(2, blueprint.getSensors().size() + 1);
        executorService = Executors.newScheduledThreadPool(poolSize);
        isRunning = true;
        
        Platform.runLater(() -> {
            if (statusLabel != null) statusLabel.setText("Simulation Running...");
        });

        // Supervisor requirement: multithreading logic (each simulator runs on a background thread)
        for (Sensor sensor : blueprint.getSensors()) {
            Runnable sensorTask = () -> {
                String readout = sensor.simulate();
                
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                String csvLine = String.join(",", timestamp, sensor.getId(), sensor.getSensorType().name(), readout);
                
                // Keep for exporting on stop -> "Dataset Options" auto save functionality!
                dataQueue.add(csvLine);
            };
            executorService.scheduleAtFixedRate(sensorTask, 0, 3, TimeUnit.SECONDS);
        }

        // Group reporting thread to cleanly structure terminal without altering the Sensor style
        Runnable reporterTask = () -> {
            System.out.println("=== Sensor Simulation: " + blueprint.getName() + " ===");
            for (Sensor sensor : blueprint.getSensors()) {
                String status = sensor.getStatus();
                if (status != null && !status.isEmpty()) {
                    System.out.println("[SENSOR] " + sensor.getSensorType().displayName + " ? " + status);
                }
            }
            System.out.println("===========================================");

            // Evaluate automation rules against the current sensor readings
            for (AutomationRule rule : rules) {
                rule.evaluateAndExecute(blueprint);
            }
            Platform.runLater(() -> refreshDeviceIndicators(blueprint));
        };
        executorService.scheduleAtFixedRate(reporterTask, 1, 3, TimeUnit.SECONDS);
    }

    public static void stopSimulation(Label statusLabel) {
        if (!isRunning || executorService == null) return;
        
        executorService.shutdown();
        try {
            executorService.awaitTermination(1, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            executorService.shutdownNow();
        }
        isRunning = false;
        
        Platform.runLater(() -> {
            if (statusLabel != null) statusLabel.setText("Simulation Stopped. Dataset saved.");
        });
        
        // Export to CSV instantly when hitting stop
        exportDataset();
    }
    
    public static void exportDataset() {
        if (dataQueue.isEmpty()) return;
        
        // Append mode or overwrite mode. We will append.
        try (PrintWriter writer = new PrintWriter(new FileWriter("simulated_sensor_data.csv", true))) {
            writer.println("Timestamp,SensorId,SensorType,Value");
            for (String line : dataQueue) {
                writer.println(line);
            }
            System.out.println("Dataset exported to simulated_sensor_data.csv locally.");
            dataQueue.clear();
        } catch (IOException e) {
            System.err.println("Failed to export dataset: " + e.getMessage());
        }
    }
}
