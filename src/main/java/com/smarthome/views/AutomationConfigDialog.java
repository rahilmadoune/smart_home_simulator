package com.smarthome.views;

import com.smarthome.automation.*;
import com.smarthome.models.*;
import com.smarthome.utils.SimulationManager;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

public class AutomationConfigDialog extends Dialog<Void> {

    public AutomationConfigDialog(HouseComponent component, Blueprint blueprint) {
        setTitle("Configure Automation Rule");
        setHeaderText("Create an automation rule for " + component.getLabel());

        ButtonType confirmButtonType = new ButtonType("Save Rule", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(confirmButtonType, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(20, 20, 10, 10));

        TextField ruleName = new TextField();
        ruleName.setPromptText("Rule Name");

        // Contextual Room
        Room contextRoom = blueprint.getRoomContaining(component);
        CheckBox roomScopeCheck = new CheckBox();
        if (contextRoom != null) {
            roomScopeCheck.setText("Apply only to " + contextRoom.getLabel());
            roomScopeCheck.setSelected(true);
        }

        // UI for Condition
        ComboBox<String> conditionType = new ComboBox<>();
        conditionType.getItems().addAll("Time-based", "Temperature Threshold", "Motion Detected", "Time + Motion");
        
        TextField tempThreshold = new TextField("31");
        tempThreshold.setPrefWidth(50);
        ComboBox<String> tempOperator = new ComboBox<>();
        tempOperator.getItems().addAll(">", "<");
        tempOperator.setValue(">");

        TextField timeOn = new TextField("23:00");
        TextField timeOff = new TextField("06:00");
        timeOn.setPrefWidth(60);
        timeOff.setPrefWidth(60);
        
        // Contextual defaulting
        if (component instanceof Sensor s && s.getSensorType() == Sensor.SensorType.TEMPERATURE) {
            conditionType.setValue("Temperature Threshold");
            ruleName.setText("Auto Temp Control");
        } else if (component instanceof SmartDevice d && d.getDeviceType() == SmartDevice.DeviceType.LIGHT) {
            conditionType.setValue("Time-based");
            ruleName.setText("Light Schedule");
        } else {
            conditionType.setValue("Motion Detected");
            ruleName.setText("Motion Action");
        }

        // UI for Action
        ComboBox<SmartDevice.DeviceType> actionDevice = new ComboBox<>();
        actionDevice.getItems().addAll(SmartDevice.DeviceType.values());
        
        ComboBox<String> actionState = new ComboBox<>();
        actionState.getItems().addAll("Turn ON", "Turn OFF");
        actionState.setValue("Turn ON");

        if (component instanceof SmartDevice d) {
            actionDevice.setValue(d.getDeviceType());
        } else if (component instanceof Sensor s) {
            if (s.getSensorType() == Sensor.SensorType.MOTION) {
                actionDevice.setValue(SmartDevice.DeviceType.LIGHT);
            } else {
                actionDevice.setValue(SmartDevice.DeviceType.AC);
            }
        } else {
            actionDevice.setValue(SmartDevice.DeviceType.AC);
        }

        int row = 0;
        grid.add(new Label("Rule Name:"), 0, row);
        grid.add(ruleName, 1, row++);
        
        if (contextRoom != null) {
            grid.add(roomScopeCheck, 1, row++);
        }

        grid.add(new Label("Condition:"), 0, row);
        grid.add(conditionType, 1, row++);
        
        VBox conditionParams = new VBox(5);
        conditionType.setOnAction(e -> {
            conditionParams.getChildren().clear();
            String cType = conditionType.getValue();
            if ("Time-based".equals(cType) || "Time + Motion".equals(cType)) {
                GridPane timeGrid = new GridPane();
                timeGrid.setHgap(5); timeGrid.setVgap(5);
                timeGrid.add(new Label("Active Start (HH:mm):"), 0, 0);
                timeGrid.add(timeOn, 1, 0);
                timeGrid.add(new Label("Active End (HH:mm):"), 0, 1);
                timeGrid.add(timeOff, 1, 1);
                conditionParams.getChildren().add(timeGrid);
            } 
            if ("Temperature Threshold".equals(cType)) {
                GridPane tempGrid = new GridPane();
                tempGrid.setHgap(5);
                tempGrid.add(new Label("Operator & Limit (°C):"), 0, 0);
                tempGrid.add(tempOperator, 1, 0);
                tempGrid.add(tempThreshold, 2, 0);
                conditionParams.getChildren().add(tempGrid);
            }
            if (getDialogPane().getScene() != null && getDialogPane().getScene().getWindow() != null) {
                getDialogPane().getScene().getWindow().sizeToScene();
            }
        });
        conditionType.getOnAction().handle(null);

        grid.add(conditionParams, 1, row++);

        grid.add(new Label("Target Device:"), 0, row);
        grid.add(actionDevice, 1, row++);
        grid.add(new Label("True State:"), 0, row);
        grid.add(actionState, 1, row++);

        getDialogPane().setContent(grid);
        
        // Dialog logic
        setResultConverter(dialogButton -> {
            if (dialogButton == confirmButtonType) {
                try {
                    String targetRoomId = (contextRoom != null && roomScopeCheck.isSelected()) ? contextRoom.getId() : null;
                    String cType = conditionType.getValue();
                    Condition cond = null;

                    if ("Time-based".equals(cType) || "Time + Motion".equals(cType)) {
                        String[] onP = timeOn.getText().split(":");
                        String[] offP = timeOff.getText().split(":");
                        cond = new TimeCondition(
                            Integer.parseInt(onP[0]), Integer.parseInt(onP[1]),
                            Integer.parseInt(offP[0]), Integer.parseInt(offP[1])
                        );
                        
                        if ("Time + Motion".equals(cType)) {
                            cond = new AndCondition(cond, new MotionCondition(targetRoomId));
                        }
                    } else if ("Temperature Threshold".equals(cType)) {
                        int t = Integer.parseInt(tempThreshold.getText().trim());
                        boolean greater = ">".equals(tempOperator.getValue());
                        cond = new TemperatureCondition(t, greater, targetRoomId);
                    } else if ("Motion Detected".equals(cType)) {
                        cond = new MotionCondition(targetRoomId);
                    }

                    Action act = new DeviceAction(actionDevice.getValue(), "Turn ON".equals(actionState.getValue()), targetRoomId);
                    SimulationManager.addRule(new AutomationRule(ruleName.getText(), cond, act));
                    System.out.println("[INFO] Registered continuous automation rule: " + ruleName.getText());
                    
                } catch (Exception ex) {
                    Alert alert = new Alert(Alert.AlertType.ERROR, "Invalid configuration: " + ex.getMessage());
                    alert.showAndWait();
                }
            }
            return null;
        });
    }
}
