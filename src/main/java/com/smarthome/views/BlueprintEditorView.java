package com.smarthome.views;

import com.smarthome.MainApp;
import com.smarthome.controllers.BlueprintCanvasController;
import com.smarthome.models.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.FileChooser;

import java.io.File;

public class BlueprintEditorView {

    private final BorderPane root;
    private final Blueprint blueprint;
    private BlueprintCanvasController controller;
    private Label statusLabel;
    private ToggleButton editModeBtn;
    private ToggleButton[] toolButtons = new ToggleButton[0];

    public BlueprintEditorView(Blueprint blueprint) {
        this.blueprint = blueprint;
        this.root = new BorderPane();
        this.root.setStyle("-fx-background-color: #ECEFF1;");

        // 1. Build top bar and status bar first (they don't need controller)
        root.setTop(buildTopBar());
        root.setBottom(buildStatusBar());

        // 2. Build canvas and CREATE controller
        Pane canvasPane = new Pane();
        canvasPane.setPrefSize(blueprint.getCanvasWidth(), blueprint.getCanvasHeight());
        this.controller = new BlueprintCanvasController(blueprint, canvasPane);

        ScrollPane scroll = new ScrollPane(canvasPane);
        scroll.setFitToHeight(false);
        scroll.setFitToWidth(false);
        scroll.setStyle("-fx-background: #ECEFF1; -fx-background-color: #ECEFF1;");
        scroll.setPadding(new Insets(16));
        root.setCenter(scroll);

        // 3. Build toolbar AFTER controller exists
        root.setLeft(buildToolbar());

        setStatus("Ready. Enable Edit Mode to start designing.");
    }

    // ─── Top Bar ─────────────────────────────────────────────────────────────

    private HBox buildTopBar() {
        HBox bar = new HBox(12);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 20, 12, 20));
        bar.setStyle("-fx-background-color: #1A237E;");

        Button backBtn = new Button("← Home");
        backBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #C5CAE9; " +
                         "-fx-font-size: 13; -fx-cursor: hand; -fx-border-color: #3949AB; " +
                         "-fx-border-radius: 6; -fx-padding: 5 12;");
        backBtn.setOnAction(e -> MainApp.showMainMenu());

        Label titleLabel = new Label("🏠  " + blueprint.getName());
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 17));
        titleLabel.setTextFill(Color.WHITE);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button undoBtn = topBtn("↩ Undo",     "#546E7A", () -> { if (controller != null) controller.undo(); });
        Button redoBtn = topBtn("↪ Redo",     "#546E7A", () -> { if (controller != null) controller.redo(); });
        Button simBtn  = topBtn("📡 Simulate Toggle", "#00695C", () -> {
            com.smarthome.utils.SimulationManager.toggleSimulation(blueprint, statusLabel);
        });
        Button rulesBtn = topBtn("⚡ Manage Rules", "#6A1B9A", () -> {
            new RuleManagerDialog().showAndWait();
        });
        Button saveBtn = topBtn("💾 Save",     "#1565C0", this::saveBlueprint);
        Button loadBtn = topBtn("📂 Load",     "#1565C0", this::loadBlueprint);

        bar.getChildren().addAll(backBtn, titleLabel, spacer, undoBtn, redoBtn, simBtn, rulesBtn, saveBtn, loadBtn);
        return bar;
    }

    // ─── Toolbar ─────────────────────────────────────────────────────────────

    private VBox buildToolbar() {
        VBox toolbar = new VBox(8);
        toolbar.setPadding(new Insets(14, 10, 14, 10));
        toolbar.setPrefWidth(165);
        toolbar.setStyle("-fx-background-color: #263238;");
        toolbar.setAlignment(Pos.TOP_CENTER);

        // Edit mode toggle
        editModeBtn = new ToggleButton("✏  Edit Mode OFF");
        editModeBtn.setPrefWidth(145);
        editModeBtn.setStyle(btnStyle("#455A64"));
        editModeBtn.setOnAction(e -> {
            boolean on = editModeBtn.isSelected();
            controller.setEditMode(on);
            editModeBtn.setText(on ? "✏  Edit Mode ON" : "✏  Edit Mode OFF");
            editModeBtn.setStyle(btnStyle(on ? "#E65100" : "#455A64"));
            setToolsEnabled(on);
            setStatus(on ? "Edit mode ON — select a tool below." : "Edit mode OFF.");
        });

        toolbar.getChildren().addAll(editModeBtn, sep("── Tools ──"));

        // Tool toggle group
        ToggleGroup tg = new ToggleGroup();
        ToggleButton wallBtn = toolBtn("🧱  Draw Wall",    tg, "wall");
        ToggleButton roomBtn = toolBtn("🟦  Add Room",     tg, "room");
        ToggleButton doorBtn = toolBtn("🚪  Add Door",     tg, "door");
        ToggleButton winBtn  = toolBtn("🪟  Add Window",   tg, "window");
        ToggleButton senBtn  = toolBtn("📡  Add Sensor",   tg, "sensor");
        ToggleButton devBtn  = toolBtn("💡  Add Device",   tg, "device");
        toolButtons = new ToggleButton[]{ wallBtn, roomBtn, doorBtn, winBtn, senBtn, devBtn };

        // Room type picker
        toolbar.getChildren().add(sep("── Room Type ──"));
        ComboBox<Room.RoomType> roomPicker = new ComboBox<>();
        roomPicker.getItems().addAll(Room.RoomType.values());
        roomPicker.setValue(Room.RoomType.CUSTOM);
        roomPicker.setPrefWidth(145);
        roomPicker.setOnAction(e -> controller.setSelectedRoomType(roomPicker.getValue()));

        // Sensor type picker
        toolbar.getChildren().add(roomBtn);
        toolbar.getChildren().add(roomPicker);
        toolbar.getChildren().add(sep("── Sensor Type ──"));
        ComboBox<Sensor.SensorType> senPicker = new ComboBox<>();
        senPicker.getItems().addAll(Sensor.SensorType.values());
        senPicker.setValue(Sensor.SensorType.MOTION);
        senPicker.setPrefWidth(145);
        senPicker.setOnAction(e -> controller.setSelectedSensorType(senPicker.getValue()));

        toolbar.getChildren().addAll(wallBtn, doorBtn, winBtn, senPicker, senBtn);

        // Device type picker
        toolbar.getChildren().add(sep("── Device Type ──"));
        ComboBox<SmartDevice.DeviceType> devPicker = new ComboBox<>();
        devPicker.getItems().addAll(SmartDevice.DeviceType.values());
        devPicker.setValue(SmartDevice.DeviceType.LIGHT);
        devPicker.setPrefWidth(145);
        devPicker.setOnAction(e -> controller.setSelectedDeviceType(devPicker.getValue()));
        toolbar.getChildren().addAll(devPicker, devBtn);

        // Tips
        toolbar.getChildren().add(sep("── Help ──"));
        Label tips = new Label("• Enable Edit Mode\n• Pick a tool\n• Click canvas to place\n• Drag to move\n• ✕ to delete\n• Dbl-click sensor\n  to simulate\n• Right-click a sensor\n  or device to set up\n  an automation rule");
        tips.setFont(Font.font("System", 10));
        tips.setTextFill(Color.web("#90A4AE"));
        tips.setWrapText(true);
        toolbar.getChildren().add(tips);

        setToolsEnabled(false);
        return toolbar;
    }

    private ToggleButton toolBtn(String label, ToggleGroup group, String toolName) {
        ToggleButton btn = new ToggleButton(label);
        btn.setToggleGroup(group);
        btn.setPrefWidth(145);
        btn.setDisable(true);
        btn.setStyle(btnStyle("#37474F"));
        btn.setOnAction(e -> {
            if (btn.isSelected()) {
                controller.setActiveTool(toolName);
                btn.setStyle(btnStyle("#1565C0"));
                setStatus("Tool: " + toolName + " — click on canvas to place.");
            } else {
                controller.setActiveTool(null);
                btn.setStyle(btnStyle("#37474F"));
                setStatus("No tool selected.");
            }
            // Reset style on other buttons
            for (ToggleButton other : toolButtons) {
                if (other != btn) other.setStyle(btnStyle("#37474F"));
            }
        });
        return btn;
    }

    private void setToolsEnabled(boolean enabled) {
        for (ToggleButton btn : toolButtons) {
            btn.setDisable(!enabled);
            if (!enabled) {
                btn.setSelected(false);
                btn.setStyle(btnStyle("#37474F"));
            }
        }
        if (!enabled && controller != null) controller.setActiveTool(null);
    }

    private Label sep(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("System", 9));
        l.setTextFill(Color.web("#546E7A"));
        l.setPadding(new Insets(4, 0, 0, 0));
        return l;
    }

    private String btnStyle(String color) {
        return "-fx-background-color: " + color + "; -fx-text-fill: white; " +
               "-fx-font-size: 12; -fx-background-radius: 6; -fx-cursor: hand; " +
               "-fx-alignment: center-left; -fx-padding: 7 10;";
    }

    // ─── Status Bar ───────────────────────────────────────────────────────────

    private HBox buildStatusBar() {
        HBox bar = new HBox();
        bar.setPadding(new Insets(5, 14, 5, 14));
        bar.setStyle("-fx-background-color: #37474F;");
        statusLabel = new Label("Initializing...");
        statusLabel.setFont(Font.font("System", 11));
        statusLabel.setTextFill(Color.web("#B0BEC5"));
        bar.getChildren().add(statusLabel);
        return bar;
    }

    private void setStatus(String msg) {
        if (statusLabel != null) statusLabel.setText(msg);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private Button topBtn(String label, String color, Runnable action) {
        Button btn = new Button(label);
        btn.setFont(Font.font("System", 12));
        btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; " +
                     "-fx-background-radius: 6; -fx-cursor: hand; -fx-padding: 5 10;");
        btn.setOnAction(e -> action.run());
        return btn;
    }

    private void saveBlueprint() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Save Blueprint");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Blueprint Files", "*.blueprint"));
        File file = fc.showSaveDialog(MainApp.primaryStage);
        if (file != null) {
            try {
                blueprint.saveToFile(file);
                setStatus("Saved: " + file.getName());
            } catch (Exception ex) {
                setStatus("Error saving: " + ex.getMessage());
            }
        }
    }

    private void loadBlueprint() {
        FileChooser fc = new FileChooser();
        fc.setTitle("Load Blueprint");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Blueprint Files", "*.blueprint"));
        File file = fc.showOpenDialog(MainApp.primaryStage);
        if (file != null) {
            try {
                Blueprint loaded = Blueprint.loadFromFile(file);
                if (loaded != null) MainApp.showEditor(loaded);
            } catch (Exception ex) {
                setStatus("Error loading: " + ex.getMessage());
            }
        }
    }

    public BorderPane getRoot() { return root; }
}
