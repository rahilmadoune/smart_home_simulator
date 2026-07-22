package com.smarthome.models;

import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;

public class Window extends HouseComponent {

    private static final double WIDTH = 40;
    private static final double HEIGHT = 8;
    private boolean open;

    public Window(double x, double y) {
        super(x, y);
        this.open = false;
    }

    @Override
    public Node draw() {
        Pane pane = new Pane();

        Rectangle outer = new Rectangle(getX(), getY(), WIDTH, HEIGHT);
        outer.setFill(Color.web("#B3E5FC"));
        outer.setStroke(Color.web("#0288D1"));
        outer.setStrokeWidth(2);

        // Center divider line (window pane)
        Line divider = new Line(getX() + WIDTH / 2, getY(), getX() + WIDTH / 2, getY() + HEIGHT);
        divider.setStroke(Color.web("#0288D1"));
        divider.setStrokeWidth(1.5);

        // Bind on move
        xProperty().addListener((obs, o, n) -> {
            outer.setX(n.doubleValue());
            divider.setStartX(n.doubleValue() + WIDTH / 2);
            divider.setEndX(n.doubleValue() + WIDTH / 2);
        });
        yProperty().addListener((obs, o, n) -> {
            outer.setY(n.doubleValue());
            divider.setStartY(n.doubleValue());
            divider.setEndY(n.doubleValue() + HEIGHT);
        });

        selectedProperty().addListener((obs, o, n) ->
            outer.setFill(n ? Color.web("#FFD54F") : Color.web("#B3E5FC")));

        pane.getChildren().addAll(outer, divider);
        return pane;
    }

    @Override
    protected String getDefaultLabel() { return "Window"; }

    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }
}
