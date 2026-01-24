package com.moneymanager.ui;

import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.text.Text;

/**
 * Main application layout with header and a simple navigation toolbar.
 * Center content can be swapped with setContent(Node).
 */
public class MainLayout extends BorderPane {

    private final ToolBar navBar;
    private final HBox header;

    public MainLayout() {
        // Header
        header = new HBox();
        header.setPadding(new Insets(12, 16, 12, 16));
        header.setSpacing(12);
        header.setStyle("-fx-background-color: #2c3e50;");

        Text title = new Text("\uD83D\uDCB0 Money Manager");
        title.setStyle("-fx-fill: white; -fx-font-size: 20px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        header.getChildren().addAll(title, spacer);
        setTop(header);

        // Navigation bar
        navBar = new ToolBar();
        navBar.setPadding(new Insets(8));
        navBar.setStyle("-fx-background-color: #ecf0f1;");
        setLeft(navBar);
    }

    public void setContent(Node node) {
        setCenter(node);
    }

    public void addNavButton(String label, Runnable onClick) {
        Button b = new Button(label);
        b.getStyleClass().add("button");
        b.setOnAction(e -> onClick.run());
        navBar.getItems().add(b);
    }
}
