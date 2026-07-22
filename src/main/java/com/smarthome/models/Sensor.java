package com.smarthome.models;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class Sensor extends HouseComponent {

    public enum SensorType {
        MOTION("🚶", "#FF6F00", "Motion"),
        TEMPERATURE("🌡", "#E53935", "Temp"),
        SMOKE("💨", "#757575", "Smoke"),
        LIGHT("💡", "#FDD835", "Light"),
        SECURITY("🔒", "#1E88E5", "Security"),
        HUMIDITY("💧", "#00ACC1", "Humidity");

        public final String icon;
        public final String colorHex;
        public final String displayName;

        SensorType(String icon, String colorHex, String displayName) {
            this.icon = icon;
            this.colorHex = colorHex;
            this.displayName = displayName;
        }
    }

    private SensorType sensorType;
    private boolean active;
    private String status;

    public Sensor(double x, double y, SensorType type) {
        super(x, y);
        this.sensorType = type;
        this.active = true;
        this.status = "OK";
        setLabel(type.displayName);
    }

    @Override
    public Node draw() {
        Pane pane = new Pane();

        Circle circle = new Circle(getX() + 18, getY() + 18, 18);
        circle.setFill(Color.web(sensorType.colorHex + "33")); // translucent
        circle.setStroke(Color.web(sensorType.colorHex));
        circle.setStrokeWidth(2.5);

        Text icon = new Text(sensorType.icon);
        icon.setFont(Font.font(14));
        icon.setX(getX() + 8);
        icon.setY(getY() + 22);

        Text label = new Text(sensorType.displayName);
        label.setFont(Font.font("System", 9));
        label.setFill(Color.web("#37474F"));
        label.setX(getX() + 2);
        label.setY(getY() + 44);

        // Pulse ring for active sensor
        Circle pulse = new Circle(getX() + 18, getY() + 18, 22);
        pulse.setFill(Color.TRANSPARENT);
        pulse.setStroke(Color.web(sensorType.colorHex + "55"));
        pulse.setStrokeWidth(1);

        xProperty().addListener((obs, o, n) -> {
            double nx = n.doubleValue();
            circle.setCenterX(nx + 18);
            pulse.setCenterX(nx + 18);
            icon.setX(nx + 8);
            label.setX(nx + 2);
        });
        yProperty().addListener((obs, o, n) -> {
            double ny = n.doubleValue();
            circle.setCenterY(ny + 18);
            pulse.setCenterY(ny + 18);
            icon.setY(ny + 22);
            label.setY(ny + 44);
        });

        selectedProperty().addListener((obs, o, n) ->
            circle.setStrokeWidth(n ? 4 : 2.5));

        pane.getChildren().addAll(pulse, circle, icon, label);
        return pane;
    }

    @Override
    protected String getDefaultLabel() { return "Sensor"; }

    public SensorType getSensorType() { return sensorType; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public String getStatus() { return status; }

    /** Simulate sensor reading */
    public String simulate() {
        status = switch (sensorType) {
            case TEMPERATURE -> "Temp: " + (int)(18 + Math.random() * 12) + "°C";
            case MOTION -> Math.random() > 0.7 ? "MOTION DETECTED" : "No motion";
            case SMOKE -> Math.random() > 0.95 ? "⚠ SMOKE ALERT!" : "Clear";
            case LIGHT -> "Lux: " + (int)(Math.random() * 1000);
            case SECURITY -> active ? "Armed" : "Disarmed";
            case HUMIDITY -> "Humidity: " + (int)(30 + Math.random() * 50) + "%";
        };
        // System.out.println("[SENSOR] " + getLabel() + " → " + status);
        return status;
    }
}
