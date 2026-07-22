package com.smarthome.models;

import javafx.beans.property.*;
import java.io.Serializable;
import java.util.UUID;

/**
 * Abstract base class for all house components.
 * All structural and smart elements extend this class.
 */
public abstract class HouseComponent implements Serializable {

    protected final String id;
    protected DoubleProperty x;
    protected DoubleProperty y;
    protected StringProperty label;
    protected BooleanProperty selected;
    protected BooleanProperty editMode;

    public HouseComponent(double x, double y) {
        this.id = UUID.randomUUID().toString();
        this.x = new SimpleDoubleProperty(x);
        this.y = new SimpleDoubleProperty(y);
        this.label = new SimpleStringProperty(getDefaultLabel());
        this.selected = new SimpleBooleanProperty(false);
        this.editMode = new SimpleBooleanProperty(false);
    }

    /** Unique ID for this component */
    public String getId() { return id; }

    /** Draw / render this component onto the canvas pane */
    public abstract javafx.scene.Node draw();

    /** Return default label for this component type */
    protected abstract String getDefaultLabel();

    // --- Property accessors ---

    public double getX() { return x.get(); }
    public void setX(double value) { x.set(value); }
    public DoubleProperty xProperty() { return x; }

    public double getY() { return y.get(); }
    public void setY(double value) { y.set(value); }
    public DoubleProperty yProperty() { return y; }

    public String getLabel() { return label.get(); }
    public void setLabel(String value) { label.set(value); }
    public StringProperty labelProperty() { return label; }

    public boolean isSelected() { return selected.get(); }
    public void setSelected(boolean value) { selected.set(value); }
    public BooleanProperty selectedProperty() { return selected; }

    public boolean isEditMode() { return editMode.get(); }
    public void setEditMode(boolean value) { editMode.set(value); }
    public BooleanProperty editModeProperty() { return editMode; }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[" + label.get() + " @(" + (int)getX() + "," + (int)getY() + ")]";
    }
}
