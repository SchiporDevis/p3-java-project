package com.moneymanager.ui;

import com.moneymanager.model.Category;
import com.moneymanager.service.CategoryService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class CategoriesController {

    @FXML private TableView<Category> table;
    @FXML private TableColumn<Category, Number> colId;
    @FXML private TableColumn<Category, String> colName;
    @FXML private TableColumn<Category, String> colType;

    @FXML private TextField nameField;
    @FXML private ComboBox<Category.TransactionType> typeBox;
    @FXML private Button addBtn;
    @FXML private Button updateBtn;
    @FXML private Button delBtn;

    private final CategoryService categoryService;

    public CategoriesController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @FXML
    public void initialize() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colId.prefWidthProperty().bind(table.widthProperty().multiply(0.1));
        colName.prefWidthProperty().bind(table.widthProperty().multiply(0.6));
        colType.prefWidthProperty().bind(table.widthProperty().multiply(0.3));

        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType().name()));
        refreshTable();

        typeBox.setItems(FXCollections.observableArrayList(Category.TransactionType.values()));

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
                showError(ex.getMessage());
            }
        });

        updateBtn.setOnAction(e -> {
            Category sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showWarn("Select a category."); return; }
            try {
                sel.setName(nameField.getText().isBlank()? sel.getName() : nameField.getText());
                if (typeBox.getValue() != null) sel.setType(typeBox.getValue());
                categoryService.updateCategory(sel);
                refreshTable();
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        delBtn.setOnAction(e -> {
            Category sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showWarn("Select a category."); return; }
            if (confirm("Delete category '" + sel.getName() + "' ?")) {
                try {
                    categoryService.deleteCategory(sel.getId());
                    refreshTable();
                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            }
        });
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(categoryService.getAll()));
    }

    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void showError(String msg) { new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait(); }
    private void showWarn(String msg) { new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait(); }
}