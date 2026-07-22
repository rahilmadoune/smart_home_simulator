package com.smarthome.models;

import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

public class Wall extends HouseComponent {

    private final DoubleProperty endX;
    private final DoubleProperty endY;
    private static final double THICKNESS = 8;

    public Wall(double startX, double startY, double endX, double endY) {
        super(startX, startY);
        this.endX = new SimpleDoubleProperty(endX);
        this.endY = new SimpleDoubleProperty(endY);
    }

    @Override
    public Node draw() {
        Pane pane = new Pane();

        Line wall = new Line();
        wall.startXProperty().bind(xProperty());
        wall.startYProperty().bind(yProperty());
        wall.endXProperty().bind(endX);
        wall.endYProperty().bind(endY);
        wall.setStroke(Color.web("#37474F"));
        wall.setStrokeWidth(THICKNESS);
        wall.setStrokeLineCap(javafx.scene.shape.StrokeLineCap.ROUND);

        // Highlight selection
        selectedProperty().addListener((obs, o, n) ->
            wall.setStroke(n ? Color.web("#1565C0") : Color.web("#37474F")));

        pane.getChildren().add(wall);
        return pane;
    }

    @Override
    protected String getDefaultLabel() { return "Wall"; }

    public double getEndX() { return endX.get(); }
    public void setEndX(double v) { endX.set(v); }
    public DoubleProperty endXProperty() { return endX; }

    public double getEndY() { return endY.get(); }
    public void setEndY(double v) { endY.set(v); }
    public DoubleProperty endYProperty() { return endY; }

    /** Returns length of wall in pixels */
    public double getLength() {
        double dx = getEndX() - getX();
        double dy = getEndY() - getY();
        return Math.sqrt(dx * dx + dy * dy);
    }

    /** Check if a point is near this wall (for selection) */
    public boolean isNear(double px, double py, double tolerance) {
        double x1 = getX(), y1 = getY(), x2 = getEndX(), y2 = getEndY();
        double len2 = (x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1);
        if (len2 == 0) return Math.hypot(px - x1, py - y1) <= tolerance;
        double t = Math.max(0, Math.min(1, ((px - x1) * (x2 - x1) + (py - y1) * (y2 - y1)) / len2));
        double nearX = x1 + t * (x2 - x1);
        double nearY = y1 + t * (y2 - y1);
        return Math.hypot(px - nearX, py - nearY) <= tolerance;
    }
}
