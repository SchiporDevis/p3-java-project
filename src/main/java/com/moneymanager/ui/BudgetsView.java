package com.moneymanager.ui;

import com.moneymanager.model.Budget;
import com.moneymanager.model.Category;
import com.moneymanager.service.BudgetService;
import com.moneymanager.service.CategoryService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.YearMonth;

public class BudgetsView extends BorderPane {

    private final BudgetService budgetService;
    private final CategoryService categoryService;

    public BudgetsView(BudgetService budgetService, CategoryService categoryService) {
        this.budgetService = budgetService;
        this.categoryService = categoryService;

        setPadding(new Insets(16));
        Label title = new Label("Budgets");
        title.getStyleClass().add("label-title");
        setTop(title);

        VBox form = new VBox(8);
        form.setPadding(new Insets(12));
        form.getStyleClass().add("card");

        ComboBox<Category> categoryBox = new ComboBox<>(FXCollections.observableArrayList(
                categoryService.getExpenseCategories()
        ));
        categoryBox.setPromptText("Expense category");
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

        TextField limitField = new TextField();
        limitField.setPromptText("Limit amount");

        DatePicker monthPicker = new DatePicker();
        monthPicker.setPromptText("Any day in month (for period)");

        Button createBtn = new Button("Create Budget");
        createBtn.getStyleClass().add("button-success");
        createBtn.setOnAction(e -> {
            try {
                if (categoryBox.getValue() == null) throw new IllegalArgumentException("Select a category");
                double limit = Double.parseDouble(limitField.getText());
                YearMonth ym = YearMonth.from(monthPicker.getValue());
                budgetService.createBudget(categoryBox.getValue().getId(), limit, ym);
                info("Budget created");
            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });

        Button updateBtn = new Button("Update Existing");
        updateBtn.setOnAction(e -> {
            try {
                if (categoryBox.getValue() == null) throw new IllegalArgumentException("Select a category");
                YearMonth ym = YearMonth.from(monthPicker.getValue());
                Budget b = budgetService.getForPeriod(categoryBox.getValue().getId(), ym);
                if (b == null) { info("No existing budget to update"); return; }
                b.setLimitAmount(Double.parseDouble(limitField.getText()));
                budgetService.updateBudget(b);
                info("Budget updated");
            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });

        HBox actions = new HBox(8, createBtn, updateBtn);
        form.getChildren().addAll(new Label("Manage Budget"), categoryBox, limitField, monthPicker, actions);
        setCenter(form);
    }

    private void info(String msg) { new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait(); }
    private void error(String msg) { new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait(); }
}
