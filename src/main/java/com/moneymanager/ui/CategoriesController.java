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
    @FXML private TableColumn<Category, String> colTypeLabel;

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
        colId.prefWidthProperty().bind(table.widthProperty().multiply(0.08));
        colName.prefWidthProperty().bind(table.widthProperty().multiply(0.45));
        colType.prefWidthProperty().bind(table.widthProperty().multiply(0.22));
        colTypeLabel.prefWidthProperty().bind(table.widthProperty().multiply(0.25));

        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colType.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getType().name()));
        colTypeLabel.setCellValueFactory(d -> {
            String label = d.getValue().getType() == Category.TransactionType.INCOME ? "💰 INCOME" : "📉 EXPENSE";
            return new SimpleStringProperty(label);
        });

        // Apply color-coded row styling based on type
        table.setRowFactory(tv -> {
            TableRow<Category> row = new TableRow<>() {
                @Override
                protected void updateItem(Category item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setStyle("");
                    } else {
                        if (item.getType() == Category.TransactionType.INCOME) {
                            // GREEN for income
                            setStyle("-fx-background-color: #e6ffe6; -fx-text-fill: #006600;");
                        } else {
                            // RED for expense
                            setStyle("-fx-background-color: #ffe6e6; -fx-text-fill: #660000;");
                        }
                    }
                }
            };
            return row;
        });

        refreshTable();

        typeBox.setItems(FXCollections.observableArrayList(Category.TransactionType.values()));

        addBtn.setOnAction(e -> {
            try {
                Category c = new Category();
                c.setName(nameField.getText());
                c.setType(typeBox.getValue());
                categoryService.createCategory(c);
                info("Category created!");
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
                info("Category updated!");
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
                    info("Category deleted!");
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

    private void info(String msg) { new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait(); }
    private void showError(String msg) { new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait(); }
    private void showWarn(String msg) { new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait(); }
}
