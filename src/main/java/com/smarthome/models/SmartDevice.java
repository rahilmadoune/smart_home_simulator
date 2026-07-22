package com.smarthome.models;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.Text;

public class SmartDevice extends HouseComponent {

    public enum DeviceType {
        LIGHT("💡", "#FBC02D", "Smart Light"),
        AC("❄", "#29B6F6", "Air Conditioner"),
        HEATER("🔥", "#EF5350", "Heater");

        public final String icon;
        public final String colorHex;
        public final String displayName;

        DeviceType(String icon, String colorHex, String displayName) {
            this.icon = icon;
            this.colorHex = colorHex;
            this.displayName = displayName;
        }
    }

    private final DeviceType deviceType;
    private final BooleanProperty isOn;
    private final BooleanProperty hasActiveRule = new SimpleBooleanProperty(false);
    private final StringProperty activeRulesTooltip = new SimpleStringProperty("No automation rules");
    private final BooleanProperty ruleHovered = new SimpleBooleanProperty(false);

    public SmartDevice(double x, double y, DeviceType type) {
        super(x, y);
        this.deviceType = type;
        this.isOn = new SimpleBooleanProperty(false);
        setLabel(type.displayName);
    }

    public DeviceType getDeviceType() { return deviceType; }
    public boolean isOn() { return isOn.get(); }
    public void setOn(boolean value) { isOn.set(value); }
    public BooleanProperty isOnProperty() { return isOn; }

    public boolean hasActiveRule() { return hasActiveRule.get(); }
    public void setHasActiveRule(boolean value) { hasActiveRule.set(value); }
    public BooleanProperty hasActiveRuleProperty() { return hasActiveRule; }

    public String getActiveRulesTooltip() { return activeRulesTooltip.get(); }
    public void setActiveRulesTooltip(String value) { activeRulesTooltip.set(value); }
    public StringProperty activeRulesTooltipProperty() { return activeRulesTooltip; }

    public boolean isRuleHovered() { return ruleHovered.get(); }
    public void setRuleHovered(boolean value) { ruleHovered.set(value); }
    public BooleanProperty ruleHoveredProperty() { return ruleHovered; }

    @Override
    public Node draw() {
        Pane pane = new Pane();

        Rectangle rect = new Rectangle(getX() + 10, getY() + 10, 26, 26);
        rect.setArcWidth(4);
        rect.setArcHeight(4);
        
        Runnable updateStyle = () -> {
            if (isOn.get()) {
                rect.setFill(Color.web(deviceType.colorHex + "55"));
                rect.setStroke(Color.web(deviceType.colorHex));
            } else {
                rect.setFill(Color.web("#E0E0E055"));
                rect.setStroke(Color.web("#9E9E9E"));
            }
        };
        updateStyle.run();
        isOn.addListener((obs, oldV, newV) -> updateStyle.run());

        rect.setStrokeWidth(2);

        Text icon = new Text(deviceType.icon);
        icon.setFont(Font.font(14));
        icon.setX(getX() + 14);
        icon.setY(getY() + 29);

        Text label = new Text(deviceType.displayName);
        label.setFont(Font.font("System", 9));
        label.setFill(Color.web("#37474F"));
        label.setX(getX() + 2);
        label.setY(getY() + 48);

        Text indicator = new Text("⚙");
        indicator.setFont(Font.font(12));
        indicator.setFill(Color.web("#E65100"));
        indicator.setX(getX() + 30);
        indicator.setY(getY() + 8);
        indicator.visibleProperty().bind(hasActiveRuleProperty());

        javafx.scene.control.Tooltip tip = new javafx.scene.control.Tooltip();
        tip.textProperty().bind(activeRulesTooltipProperty());
        javafx.scene.control.Tooltip.install(indicator, tip);

        ruleHoveredProperty().addListener((obs, o, n) -> {
            if (n) rect.setEffect(new javafx.scene.effect.DropShadow(15, Color.web("#F57C00")));
            else rect.setEffect(null);
        });

        xProperty().addListener((obs, o, n) -> {
            double nx = n.doubleValue();
            rect.setX(nx + 10);
            icon.setX(nx + 14);
            label.setX(nx + 2);
            indicator.setX(nx + 30);
        });
        yProperty().addListener((obs, o, n) -> {
            double ny = n.doubleValue();
            rect.setY(ny + 10);
            icon.setY(ny + 29);
            label.setY(ny + 48);
            indicator.setY(ny + 8);
        });

        selectedProperty().addListener((obs, o, n) ->
            rect.setStrokeWidth(n ? 3.5 : 2));

        pane.getChildren().addAll(rect, icon, label, indicator);
        return pane;
    }

    @Override
    protected String getDefaultLabel() {
        return "Smart Device";
    }
}
