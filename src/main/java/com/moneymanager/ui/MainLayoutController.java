package com.moneymanager.ui;

import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class MainLayoutController {

    @FXML private VBox navBox;
    @FXML private BorderPane root;

    public void addNavButton(String label, Runnable onClick) {
        Button b = new Button(label);
        b.getStyleClass().add("button");
        b.setMaxWidth(Double.MAX_VALUE); // fill VBox width
        b.setOnAction(e -> onClick.run());
        navBox.getChildren().add(b);
    }

    public void setContent(Node node) {
        root.setCenter(node);
    }
}