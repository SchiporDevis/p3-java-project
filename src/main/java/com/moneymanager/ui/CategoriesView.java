package com.moneymanager.ui;

import com.moneymanager.model.Category;
import com.moneymanager.service.CategoryService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class CategoriesView extends BorderPane {

    private final CategoryService categoryService;
    private final TableView<Category> table;

    public CategoriesView(CategoryService categoryService) {
        this.categoryService = categoryService;

        setPadding(new Insets(16));
        Label title = new Label("Categories");
        title.getStyleClass().add("label-title");
        setTop(title);

        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Category, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getId()));

        TableColumn<Category, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getName()));

        TableColumn<Category, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getType().name()));

        table.getColumns().addAll(colId, colName, colType);
        refreshTable();
        setCenter(table);

        VBox form = new VBox(8);
        form.setPadding(new Insets(12));
        form.getStyleClass().add("card");

        TextField nameField = new TextField();
        nameField.setPromptText("Category name");

        ComboBox<Category.TransactionType> typeBox = new ComboBox<>(FXCollections.observableArrayList(Category.TransactionType.values()));
        typeBox.setPromptText("Type");

        Button addBtn = new Button("Add");
        addBtn.getStyleClass().add("button-success");
        addBtn.setOnAction(e -> {
            try {
                Category c = new Category();
                c.setName(nameField.getText());
                c.setType(typeBox.getValue());
                categoryService.createCategory(c);
                refreshTable();
                nameField.clear();
                typeBox.setValue(null);
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK).showAndWait();
            }
        });

        Button updateBtn = new Button("Update Selected");
        updateBtn.setOnAction(e -> {
            Category sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { new Alert(Alert.AlertType.WARNING, "Select a category.").showAndWait(); return; }
            try {
                sel.setName(nameField.getText().isBlank()? sel.getName() : nameField.getText());
                if (typeBox.getValue() != null) sel.setType(typeBox.getValue());
                categoryService.updateCategory(sel);
                refreshTable();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK).showAndWait();
            }
        });

        Button delBtn = new Button("Delete Selected");
        delBtn.getStyleClass().add("button-danger");
        delBtn.setOnAction(e -> {
            Category sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { new Alert(Alert.AlertType.WARNING, "Select a category.").showAndWait(); return; }
            if (confirm("Delete category '" + sel.getName() + "' ?")) {
                try {
                    categoryService.deleteCategory(sel.getId());
                    refreshTable();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK).showAndWait();
                }
            }
        });

        HBox actions = new HBox(8, addBtn, updateBtn, delBtn);
        form.getChildren().addAll(new Label("Manage Category"), nameField, typeBox, actions);
        setRight(form);
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(categoryService.getAll()));
    }

    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
