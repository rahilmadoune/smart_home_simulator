package com.smarthome.views;

import com.smarthome.automation.AutomationRule;
import com.smarthome.utils.SimulationManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

public class RuleManagerDialog extends Dialog<Void> {
    
    public RuleManagerDialog() {
        setTitle("Rule Manager");
        setHeaderText("Manage your active automation rules");
        
        getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        
        VBox root = new VBox(10);
        root.setPadding(new Insets(10, 10, 10, 10));
        root.setPrefWidth(400);
        root.setPrefHeight(300);
        
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background-color: transparent;");
        
        VBox rulesBox = new VBox(8);
        scrollPane.setContent(rulesBox);
        
        Runnable loadRules = () -> {
            rulesBox.getChildren().clear();
            List<AutomationRule> rules = SimulationManager.getRules();
            if (rules.isEmpty()) {
                rulesBox.getChildren().add(new Label("No automation rules configured."));
                return;
            }
            
            for (AutomationRule rule : rules) {
                HBox row = new HBox(10);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setStyle("-fx-background-color: #F5F5F5; -fx-padding: 8; -fx-border-color: #E0E0E0; -fx-border-radius: 4;");
                
                Label nameLbl = new Label("⚡ " + rule.getName());
                nameLbl.setStyle("-fx-font-weight: bold; -fx-text-fill: #424242;");
                
                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);
                
                ToggleButton toggleBtn = new ToggleButton(rule.isActive() ? "ON" : "OFF");
                toggleBtn.setSelected(rule.isActive());
                toggleBtn.setStyle(getToggleStyle(rule.isActive()));
                toggleBtn.setOnAction(e -> {
                    boolean nowActive = toggleBtn.isSelected();
                    rule.setActive(nowActive);
                    toggleBtn.setText(nowActive ? "ON" : "OFF");
                    toggleBtn.setStyle(getToggleStyle(nowActive));
                    SimulationManager.notifyRuleChange();
                });
                
                Button delBtn = new Button("🗑");
                delBtn.setStyle("-fx-background-color: #EF5350; -fx-text-fill: white; -fx-cursor: hand;");
                delBtn.setOnAction(e -> {
                    SimulationManager.removeRule(rule);
                    rulesBox.getChildren().remove(row);
                    if (SimulationManager.getRules().isEmpty()) {
                        rulesBox.getChildren().add(new Label("No automation rules configured."));
                    }
                });
                
                row.getChildren().addAll(nameLbl, spacer, toggleBtn, delBtn);
                rulesBox.getChildren().add(row);
            }
        };
        
        loadRules.run();
        
        root.getChildren().add(scrollPane);
        getDialogPane().setContent(root);
    }
    
    private String getToggleStyle(boolean active) {
        if (active) {
            return "-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-cursor: hand; -fx-min-width: 45;";
        } else {
            return "-fx-background-color: #9E9E9E; -fx-text-fill: white; -fx-cursor: hand; -fx-min-width: 45;";
        }
    }
}
