package com.smarthome.models;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public class Room extends HouseComponent {

    public enum RoomType {
        BEDROOM("Bedroom", "#E8F4FD"),
        KITCHEN("Kitchen", "#FFF3E0"),
        LIVING_ROOM("Living Room", "#E8F5E9"),
        BATHROOM("Bathroom", "#F3E5F5"),
        HALLWAY("Hallway", "#FAFAFA"),
        GARAGE("Garage", "#ECEFF1"),
        OFFICE("Office", "#E0F2F1"),
        DINING("Dining Room", "#FBE9E7"),
        CUSTOM("Room", "#F5F5F5");

        public final String displayName;
        public final String colorHex;

        RoomType(String displayName, String colorHex) {
            this.displayName = displayName;
            this.colorHex = colorHex;
        }
    }

    private final DoubleProperty width;
    private final DoubleProperty height;
    private RoomType roomType;
    private final List<HouseComponent> attachedComponents = new ArrayList<>();

    public Room(double x, double y, double width, double height, RoomType type) {
        super(x, y);
        this.width = new SimpleDoubleProperty(width);
        this.height = new SimpleDoubleProperty(height);
        this.roomType = type;
        setLabel(type.displayName);
    }

    @Override
    public Node draw() {
        Pane pane = new Pane();

        Rectangle rect = new Rectangle();
        rect.xProperty().bind(xProperty());
        rect.yProperty().bind(yProperty());
        rect.widthProperty().bind(width);
        rect.heightProperty().bind(height);
        rect.setFill(Color.web(roomType.colorHex));
        rect.setStroke(Color.web("#455A64"));
        rect.setStrokeWidth(2);
        rect.setArcWidth(6);
        rect.setArcHeight(6);

        // Highlight on select
        selectedProperty().addListener((obs, o, n) ->
            rect.setStroke(n ? Color.web("#1565C0") : Color.web("#455A64")));

        Text text = new Text();
        text.textProperty().bind(labelProperty());
        text.setFont(Font.font("System", FontWeight.BOLD, 13));
        text.setFill(Color.web("#37474F"));
        text.xProperty().bind(xProperty().add(width.divide(2)).subtract(text.getBoundsInLocal().getWidth() / 2));
        text.yProperty().bind(yProperty().add(height.divide(2)));

        pane.getChildren().addAll(rect, text);
        return pane;
    }

    @Override
    protected String getDefaultLabel() { return "Room"; }

    // Getters/Setters
    public double getWidth() { return width.get(); }
    public void setWidth(double v) { width.set(v); }
    public DoubleProperty widthProperty() { return width; }

    public double getHeight() { return height.get(); }
    public void setHeight(double v) { height.set(v); }
    public DoubleProperty heightProperty() { return height; }

    public RoomType getRoomType() { return roomType; }
    public void setRoomType(RoomType type) {
        this.roomType = type;
        setLabel(type.displayName);
    }

    public List<HouseComponent> getAttachedComponents() { return attachedComponents; }

    public boolean contains(double px, double py) {
        return px >= getX() && px <= getX() + getWidth() &&
               py >= getY() && py <= getY() + getHeight();
    }
}
