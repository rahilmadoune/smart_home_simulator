package com.smarthome;

import com.smarthome.models.Blueprint;
import com.smarthome.views.BlueprintEditorView;
import com.smarthome.views.MainMenuView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    public static Stage primaryStage;

    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        primaryStage.setTitle("Smart Home Simulator");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(650);
        showMainMenu();
        primaryStage.show();
    }

    public static void showMainMenu() {
        MainMenuView menu = new MainMenuView();
        Scene scene = new Scene(menu.getRoot(), 900, 650);
        try {
            var css = MainApp.class.getResource("/styles/main.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());
        } catch (Exception ignored) {}
        primaryStage.setScene(scene);
        primaryStage.setWidth(900);
        primaryStage.setHeight(680);
    }

    public static void showEditor(Blueprint bp) {
        BlueprintEditorView editor = new BlueprintEditorView(bp);
        double w = Math.max(1150, bp.getCanvasWidth() + 280);
        double h = Math.max(720, bp.getCanvasHeight() + 150);
        Scene scene = new Scene(editor.getRoot(), w, h);
        try {
            var css = MainApp.class.getResource("/styles/main.css");
            if (css != null) scene.getStylesheets().add(css.toExternalForm());
        } catch (Exception ignored) {}
        primaryStage.setScene(scene);
        primaryStage.setWidth(w);
        primaryStage.setHeight(h);
    }

    @Override
    public void stop() throws Exception {
        // Guarantee dataset is exported if the user closes the window
        com.smarthome.utils.SimulationManager.exportDataset();
        System.out.println("Application closed. Data guaranteed saved to simulated_sensor_data.csv");
        super.stop();
        System.exit(0); // Terminate all thread pools cleanly
    }

    public static void main(String[] args) {
        launch(args);
    }
}
