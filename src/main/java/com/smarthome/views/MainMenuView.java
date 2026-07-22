package com.smarthome.views;

import com.smarthome.MainApp;
import com.smarthome.models.Blueprint;
import com.smarthome.utils.BlueprintFactory;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;

import java.util.function.Supplier;

public class MainMenuView {

    private final VBox root;

    public MainMenuView() {
        root = new VBox(0);
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #1A237E, #283593, #3949AB);");
        root.getChildren().addAll(buildHeader(), buildCardGrid(), buildFooter());
    }

    private Node buildHeader() {
        VBox header = new VBox(8);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(40, 20, 20, 20));

        Text icon = new Text("🏠");
        icon.setFont(Font.font(56));

        Text title = new Text("Smart Home Simulator");
        title.setFont(Font.font("System", FontWeight.BOLD, 30));
        title.setFill(Color.WHITE);

        Text subtitle = new Text("Design and simulate your perfect home blueprint");
        subtitle.setFont(Font.font("System", 14));
        subtitle.setFill(Color.web("#C5CAE9"));

        header.getChildren().addAll(icon, title, subtitle);
        return header;
    }

    private Node buildCardGrid() {
        VBox container = new VBox(20);
        container.setAlignment(Pos.CENTER);
        container.setPadding(new Insets(10, 60, 20, 60));

        Label sectionLabel = new Label("Choose a Predefined Blueprint");
        sectionLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        sectionLabel.setTextFill(Color.web("#C5CAE9"));

        GridPane grid = new GridPane();
        grid.setHgap(18);
        grid.setVgap(18);
        grid.setAlignment(Pos.CENTER);

        grid.add(makeCard("🏢", "F2", "2-Bedroom Apartment", "#1565C0", BlueprintFactory::createF2), 0, 0);
        grid.add(makeCard("🏠", "F3", "3-Bedroom Apartment", "#1B5E20", BlueprintFactory::createF3), 1, 0);
        grid.add(makeCard("🏡", "F4", "4-Bedroom House",     "#B71C1C", BlueprintFactory::createF4), 0, 1);
        grid.add(makeCard("🏛", "Villa", "Luxury Villa",     "#4A148C", BlueprintFactory::createVilla), 1, 1);

        // Custom blueprint button
        Button customBtn = new Button("✏   Create Your Own Blueprint");
        customBtn.setFont(Font.font("System", FontWeight.BOLD, 14));
        customBtn.setPrefWidth(480);
        customBtn.setPrefHeight(50);
        customBtn.setStyle(
            "-fx-background-color: #F57F17; -fx-text-fill: white; " +
            "-fx-background-radius: 10; -fx-cursor: hand;"
        );
        customBtn.setOnAction(e -> new CustomBlueprintDialog().show());
        customBtn.setOnMouseEntered(e -> customBtn.setStyle(
            "-fx-background-color: #FF8F00; -fx-text-fill: white; -fx-background-radius: 10; -fx-cursor: hand;"));
        customBtn.setOnMouseExited(e -> customBtn.setStyle(
            "-fx-background-color: #F57F17; -fx-text-fill: white; -fx-background-radius: 10; -fx-cursor: hand;"));

        container.getChildren().addAll(sectionLabel, grid, customBtn);
        return container;
    }

    private Node makeCard(String emoji, String title, String desc, String color, Supplier<Blueprint> factory) {
        StackPane wrapper = new StackPane(); // StackPane to ensure full click area

        VBox card = new VBox(8);
        card.setAlignment(Pos.TOP_LEFT);
        card.setPadding(new Insets(18));
        card.setPrefWidth(218);
        card.setPrefHeight(140);

        String normalStyle = "-fx-background-color: " + color + "CC; -fx-background-radius: 12;";
        String hoverStyle  = "-fx-background-color: " + color + "; -fx-background-radius: 12;";
        card.setStyle(normalStyle);

        DropShadow shadow = new DropShadow(12, Color.web("#00000066"));
        card.setEffect(shadow);

        Text emojiText = new Text(emoji);
        emojiText.setFont(Font.font(28));
        emojiText.setMouseTransparent(true);

        Text titleText = new Text(title);
        titleText.setFont(Font.font("System", FontWeight.BOLD, 18));
        titleText.setFill(Color.WHITE);
        titleText.setMouseTransparent(true);

        Text descText = new Text(desc);
        descText.setFont(Font.font("System", 11));
        descText.setFill(Color.web("#FFFFFFCC"));
        descText.setMouseTransparent(true);

        Label clickHint = new Label("Click to open →");
        clickHint.setFont(Font.font("System", 10));
        clickHint.setTextFill(Color.web("#FFFFFF88"));
        clickHint.setMouseTransparent(true);

        card.getChildren().addAll(emojiText, titleText, descText, clickHint);

        // Hover effect on card
        card.setOnMouseEntered(e -> card.setStyle(hoverStyle));
        card.setOnMouseExited(e -> card.setStyle(normalStyle));

        // Click handler on card
        card.setOnMouseClicked((MouseEvent e) -> {
            e.consume();
            Blueprint bp = factory.get();
            MainApp.showEditor(bp);
        });

        card.setCursor(javafx.scene.Cursor.HAND);

        wrapper.getChildren().add(card);
        return wrapper;
    }

    private Node buildFooter() {
        Label label = new Label("Smart Home Simulator ");
        label.setFont(Font.font("System", 11));
        label.setTextFill(Color.web("#7986CB"));
        label.setPadding(new Insets(8, 0, 14, 0));
        return label;
    }

    public VBox getRoot() { return root; }
}
