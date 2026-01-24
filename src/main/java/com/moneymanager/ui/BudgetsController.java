package com.moneymanager.ui;

import com.moneymanager.model.Budget;
import com.moneymanager.model.Category;
import com.moneymanager.service.BudgetService;
import com.moneymanager.service.CategoryService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.YearMonth;

public class BudgetsController {

    @FXML private ComboBox<Category> categoryBox;
    @FXML private TextField limitField;
    @FXML private DatePicker monthPicker;
    @FXML private Button createBtn;
    @FXML private Button updateBtn;

    private final BudgetService budgetService;
    private final CategoryService categoryService;

    public BudgetsController(BudgetService budgetService, CategoryService categoryService) {
        this.budgetService = budgetService;
        this.categoryService = categoryService;
    }

    @FXML
    public void initialize() {
        // Make DatePicker non-editable (calendar only)
        monthPicker.setEditable(false);

        categoryBox.setItems(FXCollections.observableArrayList(categoryService.getExpenseCategories()));
        categoryBox.setCellFactory(list -> new ListCell<>() {
            @Override protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        categoryBox.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });

        createBtn.setOnAction(e -> {
            try {
                if (categoryBox.getValue() == null) throw new IllegalArgumentException("Select a category");
                double limit = Double.parseDouble(limitField.getText());
                YearMonth ym = YearMonth.from(monthPicker.getValue());
                budgetService.createBudget(categoryBox.getValue().getId(), limit, ym);
                info("Budget created");
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        updateBtn.setOnAction(e -> {
            try {
                if (categoryBox.getValue() == null) throw new IllegalArgumentException("Select a category");
                YearMonth ym = YearMonth.from(monthPicker.getValue());
                Budget b = budgetService.getForPeriod(categoryBox.getValue().getId(), ym);
                if (b == null) { info("No existing budget to update"); return; }
                b.setLimitAmount(Double.parseDouble(limitField.getText()));
                budgetService.updateBudget(b);
                info("Budget updated");
            } catch (Exception ex) { error(ex.getMessage()); }
        });
    }

    private void info(String msg) { new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait(); }
    private void error(String msg) { new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait(); }
}