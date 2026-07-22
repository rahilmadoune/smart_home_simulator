module com.smarthome {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.desktop;

    opens com.smarthome to javafx.fxml;
    opens com.smarthome.controllers to javafx.fxml;
    opens com.smarthome.views to javafx.fxml;
    opens com.smarthome.models to javafx.base;

    exports com.smarthome;
    exports com.smarthome.controllers;
    exports com.smarthome.models;
    exports com.smarthome.views;
    exports com.smarthome.utils;
}
