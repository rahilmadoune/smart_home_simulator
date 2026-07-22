package com.smarthome.models;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Represents a complete house blueprint.
 * Contains all rooms, walls, doors, windows, and sensors.
 */
public class Blueprint implements Serializable {

    public enum BlueprintType {
        F2("F2 - 2 Bedroom Apartment"),
        F3("F3 - 3 Bedroom Apartment"),
        F4("F4 - 4 Bedroom House"),
        VILLA("Villa"),
        CUSTOM("Custom Blueprint");

        public final String displayName;
        BlueprintType(String displayName) { this.displayName = displayName; }
    }

    private String name;
    private BlueprintType type;
    private double canvasWidth;
    private double canvasHeight;
    private final List<Room> rooms = new ArrayList<>();
    private final List<Wall> walls = new ArrayList<>();
    private final List<Door> doors = new ArrayList<>();
    private final List<Window> windows = new ArrayList<>();
    private final List<Sensor> sensors = new ArrayList<>();
    private final List<SmartDevice> devices = new ArrayList<>();

    public Blueprint(String name, BlueprintType type, double canvasWidth, double canvasHeight) {
        this.name = name;
        this.type = type;
        this.canvasWidth = canvasWidth;
        this.canvasHeight = canvasHeight;
    }

    // --- Component management ---

    public void addRoom(Room r) { rooms.add(r); }
    public void removeRoom(Room r) { rooms.remove(r); }

    public void addWall(Wall w) { walls.add(w); }
    public void removeWall(Wall w) { walls.remove(w); }

    public void addDoor(Door d) { doors.add(d); }
    public void removeDoor(Door d) { doors.remove(d); }

    public void addWindow(Window w) { windows.add(w); }
    public void removeWindow(Window w) { windows.remove(w); }

    public void addSensor(Sensor s) { sensors.add(s); }
    public void removeSensor(Sensor s) { sensors.remove(s); }

    public void addDevice(SmartDevice d) { devices.add(d); }
    public void removeDevice(SmartDevice d) { devices.remove(d); }

    /** Get all components as a flat list */
    public List<HouseComponent> getAllComponents() {
        List<HouseComponent> all = new ArrayList<>();
        all.addAll(rooms);
        all.addAll(walls);
        all.addAll(doors);
        all.addAll(windows);
        all.addAll(sensors);
        all.addAll(devices);
        return all;
    }

    /** Find the room (if any) whose bounds contain the given component's position */
    public Room getRoomContaining(HouseComponent component) {
        if (component == null) return null;
        for (Room r : rooms) {
            if (r.contains(component.getX(), component.getY())) {
                return r;
            }
        }
        return null;
    }

    /** Simulate all sensors and print status */
    public void simulateAllSensors() {
        System.out.println("=== Sensor Simulation: " + name + " ===");
        sensors.forEach(Sensor::simulate);
        System.out.println("===========================================");
    }

    // --- Persistence ---

    public void saveToFile(File file) throws IOException {
        // Save as a simple text-based format
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            pw.println("BLUEPRINT:" + name + ":" + type.name() + ":" + canvasWidth + ":" + canvasHeight);
            rooms.forEach(r -> pw.println("ROOM:" + r.getX() + ":" + r.getY() + ":" +
                r.getWidth() + ":" + r.getHeight() + ":" + r.getRoomType().name() + ":" + r.getLabel()));
            walls.forEach(w -> pw.println("WALL:" + w.getX() + ":" + w.getY() + ":" + w.getEndX() + ":" + w.getEndY()));
            doors.forEach(d -> pw.println("DOOR:" + d.getX() + ":" + d.getY()));
            windows.forEach(w -> pw.println("WINDOW:" + w.getX() + ":" + w.getY()));
            sensors.forEach(s -> pw.println("SENSOR:" + s.getX() + ":" + s.getY() + ":" + s.getSensorType().name()));
            devices.forEach(d -> pw.println("DEVICE:" + d.getX() + ":" + d.getY() + ":" + d.getDeviceType().name()));
        }
    }

    public static Blueprint loadFromFile(File file) throws IOException {
        Blueprint bp = null;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(":");
                switch (parts[0]) {
                    case "BLUEPRINT" -> {
                        bp = new Blueprint(parts[1],
                            BlueprintType.valueOf(parts[2]),
                            Double.parseDouble(parts[3]),
                            Double.parseDouble(parts[4]));
                    }
                    case "ROOM" -> {
                        if (bp != null) {
                            Room r = new Room(Double.parseDouble(parts[1]), Double.parseDouble(parts[2]),
                                Double.parseDouble(parts[3]), Double.parseDouble(parts[4]),
                                Room.RoomType.valueOf(parts[5]));
                            if (parts.length > 6) r.setLabel(parts[6]);
                            bp.addRoom(r);
                        }
                    }
                    case "WALL" -> {
                        if (bp != null) bp.addWall(new Wall(
                            Double.parseDouble(parts[1]), Double.parseDouble(parts[2]),
                            Double.parseDouble(parts[3]), Double.parseDouble(parts[4])));
                    }
                    case "DOOR" -> {
                        if (bp != null) bp.addDoor(new Door(
                            Double.parseDouble(parts[1]), Double.parseDouble(parts[2])));
                    }
                    case "WINDOW" -> {
                        if (bp != null) bp.addWindow(new Window(
                            Double.parseDouble(parts[1]), Double.parseDouble(parts[2])));
                    }
                    case "SENSOR" -> {
                        if (bp != null) bp.addSensor(new Sensor(
                            Double.parseDouble(parts[1]), Double.parseDouble(parts[2]),
                            Sensor.SensorType.valueOf(parts[3])));
                    }
                    case "DEVICE" -> {
                        if (bp != null) bp.addDevice(new SmartDevice(
                            Double.parseDouble(parts[1]), Double.parseDouble(parts[2]),
                            SmartDevice.DeviceType.valueOf(parts[3])));
                    }
                }
            }
        }
        return bp;
    }

    // --- Getters/Setters ---

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BlueprintType getType() { return type; }
    public double getCanvasWidth() { return canvasWidth; }
    public double getCanvasHeight() { return canvasHeight; }
    public List<Room> getRooms() { return rooms; }
    public List<Wall> getWalls() { return walls; }
    public List<Door> getDoors() { return doors; }
    public List<Window> getWindows() { return windows; }
    public List<Sensor> getSensors() { return sensors; }
    public List<SmartDevice> getDevices() { return devices; }
}
