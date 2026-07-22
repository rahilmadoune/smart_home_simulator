package com.smarthome.models;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

public class Door extends HouseComponent {

    private static final double WIDTH = 36;
    private static final double HEIGHT = 10;
    private boolean open;

    public Door(double x, double y) {
        super(x, y);
        this.open = false;
    }

    @Override
    public Node draw() {
        Pane pane = new Pane();

        // Door frame (rectangle)
        Rectangle frame = new Rectangle(getX() - 2, getY() - 2, WIDTH + 4, HEIGHT + 4);
        frame.setFill(Color.TRANSPARENT);
        frame.setStroke(Color.web("#5D4037"));
        frame.setStrokeWidth(1.5);

        // Door panel
        Rectangle door = new Rectangle(getX(), getY(), WIDTH, HEIGHT);
        door.setFill(Color.web("#8D6E63"));
        door.setStroke(Color.web("#5D4037"));
        door.setStrokeWidth(1.5);

        // Door swing arc
        Arc swing = new Arc(getX(), getY() + HEIGHT / 2, WIDTH, WIDTH, -90, -90);
        swing.setType(ArcType.OPEN);
        swing.setFill(Color.TRANSPARENT);
        swing.setStroke(Color.web("#8D6E63"));
        swing.setStrokeWidth(1);
        swing.getStrokeDashArray().addAll(4.0, 4.0);

        // Bind positions
        xProperty().addListener((obs, o, n) -> {
            frame.setX(n.doubleValue() - 2);
            door.setX(n.doubleValue());
            swing.setCenterX(n.doubleValue());
        });
        yProperty().addListener((obs, o, n) -> {
            frame.setY(n.doubleValue() - 2);
            door.setY(n.doubleValue());
            swing.setCenterY(n.doubleValue() + HEIGHT / 2);
        });

        selectedProperty().addListener((obs, o, n) ->
            door.setFill(n ? Color.web("#FF8F00") : Color.web("#8D6E63")));

        pane.getChildren().addAll(swing, frame, door);
        return pane;
    }

    @Override
    protected String getDefaultLabel() { return "Door"; }

    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }
    public void toggle() { this.open = !this.open; }
}
