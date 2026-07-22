package com.smarthome.controllers;

import com.smarthome.models.*;
import com.smarthome.utils.UndoRedoManager;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.*;

import java.util.*;

/**
 * Controls the blueprint canvas — rendering, interactions, edit mode, drag & drop.
 */
public class BlueprintCanvasController {

    private final Blueprint blueprint;
    private final Pane canvas;
    private final UndoRedoManager undoRedo = new UndoRedoManager();

    private boolean editMode = false;
    private String activeTool = null; // "wall", "room", "door", "window", "sensor", "device"

    // Wall drawing state
    private boolean drawingWall = false;
    private Line previewLine;
    private double wallStartX, wallStartY;

    // Room drawing state
    private boolean drawingRoom = false;
    private Rectangle previewRect;
    private double roomStartX, roomStartY;
    private Room.RoomType selectedRoomType = Room.RoomType.CUSTOM;
    private Sensor.SensorType selectedSensorType = Sensor.SensorType.MOTION;
    private SmartDevice.DeviceType selectedDeviceType = SmartDevice.DeviceType.LIGHT;

    // Drag state
    private HouseComponent dragging = null;
    private double dragOffsetX, dragOffsetY;

    // Resize state for walls
    private Wall resizingWall = null;
    private boolean resizingEnd = false;

    // Visual nodes map
    private final Map<String, Node> componentNodes = new LinkedHashMap<>();
    private final Map<String, Node> deleteButtons = new HashMap<>();

    public BlueprintCanvasController(Blueprint blueprint, Pane canvas) {
        this.blueprint = blueprint;
        this.canvas = canvas;
        canvas.setStyle("-fx-background-color: #FAFAFA;");
        canvas.setPrefSize(blueprint.getCanvasWidth(), blueprint.getCanvasHeight());
        renderAll();
        setupCanvasInteraction();
    }

    // ─── Rendering ───────────────────────────────────────────────────────────

    public void renderAll() {
        canvas.getChildren().clear();
        componentNodes.clear();
        deleteButtons.clear();

        drawGrid();

        // Draw in order: rooms, walls, doors, windows, sensors, devices
        blueprint.getRooms().forEach(this::renderComponent);
        blueprint.getWalls().forEach(this::renderComponent);
        blueprint.getDoors().forEach(this::renderComponent);
        blueprint.getWindows().forEach(this::renderComponent);
        blueprint.getSensors().forEach(this::renderComponent);
        blueprint.getDevices().forEach(this::renderComponent);

        if (editMode) updateDeleteButtons();
    }

    private void drawGrid() {
        double w = blueprint.getCanvasWidth();
        double h = blueprint.getCanvasHeight();
        int step = 25;
        for (double x = 0; x <= w; x += step) {
            Line vl = new Line(x, 0, x, h);
            vl.setStroke(Color.web("#E0E0E0"));
            vl.setStrokeWidth(0.5);
            canvas.getChildren().add(vl);
        }
        for (double y = 0; y <= h; y += step) {
            Line hl = new Line(0, y, w, y);
            hl.setStroke(Color.web("#E0E0E0"));
            hl.setStrokeWidth(0.5);
            canvas.getChildren().add(hl);
        }
    }

    private void renderComponent(HouseComponent comp) {
        Node node = comp.draw();
        node.setUserData(comp);
        componentNodes.put(comp.getId(), node);
        canvas.getChildren().add(node);
        setupComponentInteraction(comp, node);
    }

    // ─── Edit-mode delete buttons ─────────────────────────────────────────────

    private void updateDeleteButtons() {
        deleteButtons.values().forEach(canvas.getChildren()::remove);
        deleteButtons.clear();
        if (!editMode) return;

        blueprint.getAllComponents().forEach(comp -> {
            Button btn = new Button("✕");
            btn.setStyle(
                "-fx-background-color: #F44336; -fx-text-fill: white; " +
                "-fx-font-size: 9px; -fx-padding: 1 3 1 3; -fx-background-radius: 8; " +
                "-fx-cursor: hand;"
            );
            double bx = comp.getX();
            double by = comp.getY() - 12;
            btn.setLayoutX(bx);
            btn.setLayoutY(by);
            btn.setOnAction(e -> deleteComponent(comp));
            deleteButtons.put(comp.getId(), btn);
            canvas.getChildren().add(btn);
        });
    }

    private void deleteComponent(HouseComponent comp) {
        undoRedo.record(
            () -> { addToBlueprint(comp); renderAll(); },  // redo = re-add
            () -> { removeFromBlueprint(comp); renderAll(); } // undo = remove
        );
        removeFromBlueprint(comp);
        renderAll();
    }

    private void addToBlueprint(HouseComponent comp) {
        if (comp instanceof Room r) blueprint.addRoom(r);
        else if (comp instanceof Wall w) blueprint.addWall(w);
        else if (comp instanceof Door d) blueprint.addDoor(d);
        else if (comp instanceof Window w) blueprint.addWindow(w);
        else if (comp instanceof Sensor s) blueprint.addSensor(s);
        else if (comp instanceof SmartDevice sd) blueprint.addDevice(sd);
    }

    private void removeFromBlueprint(HouseComponent comp) {
        if (comp instanceof Room r) blueprint.removeRoom(r);
        else if (comp instanceof Wall w) blueprint.removeWall(w);
        else if (comp instanceof Door d) blueprint.removeDoor(d);
        else if (comp instanceof Window w) blueprint.removeWindow(w);
        else if (comp instanceof Sensor s) blueprint.removeSensor(s);
        else if (comp instanceof SmartDevice sd) blueprint.removeDevice(sd);
    }

    // ─── Canvas mouse interaction ─────────────────────────────────────────────

    private void setupCanvasInteraction() {
        canvas.setOnMousePressed(e -> {
            if (e.getButton() != MouseButton.PRIMARY) return;
            double mx = e.getX(), my = e.getY();

            if ("wall".equals(activeTool)) {
                drawingWall = true;
                wallStartX = mx; wallStartY = my;
                previewLine = new Line(mx, my, mx, my);
                previewLine.setStroke(Color.web("#37474F88"));
                previewLine.setStrokeWidth(8);
                previewLine.setStrokeLineCap(StrokeLineCap.ROUND);
                canvas.getChildren().add(previewLine);

            } else if ("room".equals(activeTool)) {
                drawingRoom = true;
                roomStartX = mx; roomStartY = my;
                previewRect = new Rectangle(mx, my, 0, 0);
                previewRect.setFill(Color.web("#90CAF955"));
                previewRect.setStroke(Color.web("#1565C0"));
                previewRect.setStrokeWidth(1.5);
                previewRect.getStrokeDashArray().addAll(6.0, 4.0);
                canvas.getChildren().add(previewRect);

            } else if ("door".equals(activeTool)) {
                Door d = new Door(mx - 18, my - 5);
                undoRedo.record(() -> { blueprint.addDoor(d); renderAll(); },
                                () -> { blueprint.removeDoor(d); renderAll(); });
                blueprint.addDoor(d);
                renderAll();

            } else if ("window".equals(activeTool)) {
                Window w = new Window(mx - 20, my - 4);
                undoRedo.record(() -> { blueprint.addWindow(w); renderAll(); },
                                () -> { blueprint.removeWindow(w); renderAll(); });
                blueprint.addWindow(w);
                renderAll();

            } else if ("sensor".equals(activeTool)) {
                Sensor s = new Sensor(mx - 18, my - 18, selectedSensorType);
                undoRedo.record(() -> { blueprint.addSensor(s); renderAll(); },
                                () -> { blueprint.removeSensor(s); renderAll(); });
                blueprint.addSensor(s);
                renderAll();

            } else if ("device".equals(activeTool)) {
                SmartDevice d = new SmartDevice(mx - 18, my - 18, selectedDeviceType);
                undoRedo.record(() -> { blueprint.addDevice(d); renderAll(); },
                                () -> { blueprint.removeDevice(d); renderAll(); });
                blueprint.addDevice(d);
                renderAll();
            }
        });

        canvas.setOnMouseDragged(e -> {
            double mx = e.getX(), my = e.getY();
            if (drawingWall && previewLine != null) {
                previewLine.setEndX(snap(mx));
                previewLine.setEndY(snap(my));
            } else if (drawingRoom && previewRect != null) {
                double x = Math.min(mx, roomStartX);
                double y = Math.min(my, roomStartY);
                double w = Math.abs(mx - roomStartX);
                double h = Math.abs(my - roomStartY);
                previewRect.setX(x); previewRect.setY(y);
                previewRect.setWidth(w); previewRect.setHeight(h);
            } else if (dragging != null) {
                dragging.setX(snap(mx - dragOffsetX));
                dragging.setY(snap(my - dragOffsetY));
                renderAll();
            }
        });

        canvas.setOnMouseReleased(e -> {
            if (drawingWall && previewLine != null) {
                canvas.getChildren().remove(previewLine);
                double ex = snap(previewLine.getEndX()), ey = snap(previewLine.getEndY());
                if (Math.hypot(ex - wallStartX, ey - wallStartY) > 10) {
                    Wall w = new Wall(snap(wallStartX), snap(wallStartY), ex, ey);
                    undoRedo.record(() -> { blueprint.addWall(w); renderAll(); },
                                    () -> { blueprint.removeWall(w); renderAll(); });
                    blueprint.addWall(w);
                    renderAll();
                }
                drawingWall = false;
                previewLine = null;

            } else if (drawingRoom && previewRect != null) {
                canvas.getChildren().remove(previewRect);
                double w = previewRect.getWidth(), h = previewRect.getHeight();
                if (w > 20 && h > 20) {
                    Room r = new Room(previewRect.getX(), previewRect.getY(), w, h, selectedRoomType);
                    undoRedo.record(() -> { blueprint.addRoom(r); renderAll(); },
                                    () -> { blueprint.removeRoom(r); renderAll(); });
                    blueprint.addRoom(r);
                    renderAll();
                }
                drawingRoom = false;
                previewRect = null;

            } else if (dragging != null) {
                dragging = null;
                renderAll();
            }
        });

        canvas.setCursor(Cursor.DEFAULT);
    }

    private void setupComponentInteraction(HouseComponent comp, Node node) {
        node.setOnMousePressed(e -> {
            if (!editMode || activeTool != null) return;
            e.consume();
            dragging = comp;
            dragOffsetX = e.getX() - comp.getX();
            dragOffsetY = e.getY() - comp.getY();
            comp.setSelected(true);
        });

        node.setOnMouseReleased(e -> {
            if (dragging == comp) {
                double oldX = comp.getX(), oldY = comp.getY();
                dragging = null;
                comp.setSelected(false);
                renderAll();
            }
        });

        // Click to highlight room
        if (comp instanceof Room) {
            node.setOnMouseClicked(e -> {
                if (activeTool != null) return;
                blueprint.getRooms().forEach(r -> r.setSelected(false));
                comp.setSelected(!comp.isSelected());
                renderAll();
                System.out.println("[INFO] Selected: " + comp);
            });
        }

        // Simulate sensor on double click
        if (comp instanceof Sensor s) {
            node.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2) {
                    String result = s.simulate();
                    Tooltip tip = new Tooltip(result);
                    tip.show(node, e.getScreenX(), e.getScreenY());
                    new Thread(() -> {
                        try { Thread.sleep(2000); }
                        catch (InterruptedException ex) {}
                        javafx.application.Platform.runLater(tip::hide);
                    }).start();
                }
            });
        }

        // Right-click a sensor or device to configure an automation rule for it
        if (comp instanceof Sensor || comp instanceof SmartDevice) {
            node.setOnContextMenuRequested(e -> {
                e.consume();
                com.smarthome.views.AutomationConfigDialog dialog =
                        new com.smarthome.views.AutomationConfigDialog(comp, blueprint);
                dialog.showAndWait();
            });
        }

        if (editMode) {
            node.setCursor(Cursor.MOVE);
        }
    }

    // ─── Snap to grid ─────────────────────────────────────────────────────────

    private double snap(double v) {
        double grid = 12.5;
        return Math.round(v / grid) * grid;
    }

    // ─── Edit mode ────────────────────────────────────────────────────────────

    public void setEditMode(boolean on) {
        this.editMode = on;
        if (!on) setActiveTool(null);
        renderAll();
    }

    public boolean isEditMode() { return editMode; }

    public void setActiveTool(String tool) {
        this.activeTool = tool;
        if ("wall".equals(tool) || "room".equals(tool)) {
            canvas.setCursor(Cursor.CROSSHAIR);
        } else if (tool != null) {
            canvas.setCursor(Cursor.HAND);
        } else {
            canvas.setCursor(Cursor.DEFAULT);
        }
    }

    public void setSelectedRoomType(Room.RoomType type) { this.selectedRoomType = type; }
    public void setSelectedSensorType(Sensor.SensorType type) { this.selectedSensorType = type; }
    public void setSelectedDeviceType(SmartDevice.DeviceType type) { this.selectedDeviceType = type; }

    public void undo() { undoRedo.undo(); renderAll(); }
    public void redo() { undoRedo.redo(); renderAll(); }
    public boolean canUndo() { return undoRedo.canUndo(); }
    public boolean canRedo() { return undoRedo.canRedo(); }

    public Blueprint getBlueprint() { return blueprint; }
    public Pane getCanvas() { return canvas; }
}
