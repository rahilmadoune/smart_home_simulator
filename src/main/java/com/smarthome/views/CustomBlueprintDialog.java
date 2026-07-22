package com.smarthome.views;

import com.smarthome.MainApp;
import com.smarthome.models.Blueprint;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class CustomBlueprintDialog {

    public void show() {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.initOwner(MainApp.primaryStage);
        dialog.setTitle("Create Custom Blueprint");
        dialog.setResizable(false);

        VBox root = new VBox(16);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(32));
        root.setStyle("-fx-background-color: #1A237E;");

        Text icon = new Text("✏");
        icon.setFont(Font.font(36));
        icon.setFill(Color.WHITE);

        Text title = new Text("Create Your Blueprint");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));
        title.setFill(Color.WHITE);

        Text sub = new Text("Set the canvas size then click Create");
        sub.setFont(Font.font("System", 13));
        sub.setFill(Color.web("#C5CAE9"));

        // Form
        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(14);
        form.setAlignment(Pos.CENTER);

        Label nameLabel = styledLabel("Blueprint Name:");
        TextField nameField = new TextField("My Home");
        nameField.setPrefWidth(200);

        Label widthLabel = styledLabel("Canvas Width (px):");
        Spinner<Integer> widthSpinner = new Spinner<>(400, 2000, 900, 50);
        widthSpinner.setEditable(true);
        widthSpinner.setPrefWidth(140);

        Label heightLabel = styledLabel("Canvas Height (px):");
        Spinner<Integer> heightSpinner = new Spinner<>(400, 1500, 650, 50);
        heightSpinner.setEditable(true);
        heightSpinner.setPrefWidth(140);

        form.add(nameLabel, 0, 0);   form.add(nameField, 1, 0);
        form.add(widthLabel, 0, 1);  form.add(widthSpinner, 1, 1);
        form.add(heightLabel, 0, 2); form.add(heightSpinner, 1, 2);

        // Preset buttons
        Label presetsLabel = new Label("Quick presets:");
        presetsLabel.setTextFill(Color.web("#90CAF9"));
        presetsLabel.setFont(Font.font(12));

        HBox presets = new HBox(10);
        presets.setAlignment(Pos.CENTER);
        for (String[] p : new String[][]{
                {"Studio 700×500", "700", "500"},
                {"Apartment 900×650", "900", "650"},
                {"House 1100×750", "1100", "750"}}) {
            Button btn = new Button(p[0]);
            btn.setStyle("-fx-background-color: #283593; -fx-text-fill: white; " +
                         "-fx-font-size: 11; -fx-background-radius: 6; -fx-cursor: hand;");
            final String pw = p[1], ph = p[2];
            btn.setOnAction(e -> {
                widthSpinner.getValueFactory().setValue(Integer.parseInt(pw));
                heightSpinner.getValueFactory().setValue(Integer.parseInt(ph));
            });
            presets.getChildren().add(btn);
        }

        // Action buttons
        HBox actions = new HBox(16);
        actions.setAlignment(Pos.CENTER);

        Button cancelBtn = new Button("Cancel");
        cancelBtn.setPrefWidth(100);
        cancelBtn.setStyle("-fx-background-color: #455A64; -fx-text-fill: white; " +
                           "-fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 8 20;");
        cancelBtn.setOnAction(e -> dialog.close());

        Button createBtn = new Button("Create Blueprint");
        createBtn.setPrefWidth(170);
        createBtn.setFont(Font.font("System", FontWeight.BOLD, 13));
        createBtn.setStyle("-fx-background-color: #F57F17; -fx-text-fill: white; " +
                           "-fx-background-radius: 8; -fx-cursor: hand; -fx-padding: 8 20;");
        createBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) name = "My Blueprint";
            int w = widthSpinner.getValue();
            int h = heightSpinner.getValue();
            Blueprint bp = new Blueprint(name, Blueprint.BlueprintType.CUSTOM, w, h);
            dialog.close();
            // Use MainApp.showEditor for reliable scene switching
            MainApp.showEditor(bp);
        });

        actions.getChildren().addAll(cancelBtn, createBtn);
        root.getChildren().addAll(icon, title, sub, form, presetsLabel, presets, actions);

        Scene scene = new Scene(root, 460, 420);
        dialog.setScene(scene);
        dialog.show();
    }

    private Label styledLabel(String text) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("System", 13));
        lbl.setTextFill(Color.web("#E3F2FD"));
        return lbl;
    }
}
