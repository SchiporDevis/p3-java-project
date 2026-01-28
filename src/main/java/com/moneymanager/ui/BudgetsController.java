package com.moneymanager.ui;

import com.moneymanager.model.Budget;
import com.moneymanager.model.Category;
import com.moneymanager.service.BudgetService;
import com.moneymanager.service.CategoryService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

public class BudgetsController {

    @FXML private TableView<BudgetViewModel> table;
    @FXML private TableColumn<BudgetViewModel, String> colCategory;
    @FXML private TableColumn<BudgetViewModel, String> colPeriod;
    @FXML private TableColumn<BudgetViewModel, String> colLimit;
    @FXML private TableColumn<BudgetViewModel, String> colSpent;
    @FXML private TableColumn<BudgetViewModel, String> colRemaining;
    @FXML private TableColumn<BudgetViewModel, String> colProgress;
    @FXML private TableColumn<BudgetViewModel, String> colStatus;

    @FXML private ComboBox<Category> categoryBox;
    @FXML private TextField limitField;
    @FXML private DatePicker monthPicker;
    @FXML private Button createBtn;
    @FXML private Button updateBtn;
    @FXML private Button deleteBtn;
    @FXML private Button refreshBtn;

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
        
        // Set default date to current date
        monthPicker.setValue(LocalDate.now());

        // Setup table columns with proportional widths
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colCategory.prefWidthProperty().bind(table.widthProperty().multiply(0.20));
        colPeriod.prefWidthProperty().bind(table.widthProperty().multiply(0.12));
        colLimit.prefWidthProperty().bind(table.widthProperty().multiply(0.13));
        colSpent.prefWidthProperty().bind(table.widthProperty().multiply(0.13));
        colRemaining.prefWidthProperty().bind(table.widthProperty().multiply(0.13));
        colProgress.prefWidthProperty().bind(table.widthProperty().multiply(0.14));
        colStatus.prefWidthProperty().bind(table.widthProperty().multiply(0.15));

        // Setup cell value factories
        colCategory.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCategoryName()));
        colPeriod.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPeriod().toString()));
        colLimit.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f", d.getValue().getLimit())));
        colSpent.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f", d.getValue().getSpent())));
        colRemaining.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f", d.getValue().getRemaining())));
        colProgress.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.1f%%", d.getValue().getProgressPercent())));
        colStatus.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        // Apply color-coded row styling based on budget status
        table.setRowFactory(tv -> {
            TableRow<BudgetViewModel> row = new TableRow<>() {
                @Override
                protected void updateItem(BudgetViewModel item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setStyle("");
                    } else {
                        if (item.isOverspent()) {
                            // RED for overspent budgets
                            setStyle("-fx-background-color: #ffcccc; -fx-text-fill: #cc0000; -fx-font-weight: bold;");
                        } else if (item.isWarning()) {
                            // ORANGE for warning (90%+)
                            setStyle("-fx-background-color: #ffe6cc; -fx-text-fill: #cc6600;");
                        } else if (item.isCaution()) {
                            // YELLOW for caution (75%+)
                            setStyle("-fx-background-color: #ffffcc; -fx-text-fill: #666600;");
                        } else {
                            // GREEN-ish for OK
                            setStyle("-fx-background-color: #e6ffe6;");
                        }
                    }
                }
            };
            return row;
        });

        // Setup category combo box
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

        // Button handlers
        createBtn.setOnAction(e -> {
            try {
                if (categoryBox.getValue() == null) throw new IllegalArgumentException("Select a category");
                double limit = Double.parseDouble(limitField.getText());
                YearMonth ym = YearMonth.from(monthPicker.getValue());
                budgetService.createBudget(categoryBox.getValue().getId(), limit, ym);
                info("Budget created successfully!");
                refreshTable();
                limitField.clear();
                categoryBox.setValue(null);
                monthPicker.setValue(LocalDate.now());
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        updateBtn.setOnAction(e -> {
            try {
                if (categoryBox.getValue() == null) throw new IllegalArgumentException("Select a category");
                YearMonth ym = YearMonth.from(monthPicker.getValue());
                Budget b = budgetService.getForPeriod(categoryBox.getValue().getId(), ym);
                if (b == null) { 
                    info("No existing budget found for this category and period.\nUse 'Create Budget' instead."); 
                    return; 
                }
                b.setLimitAmount(Double.parseDouble(limitField.getText()));
                budgetService.updateBudget(b);
                info("Budget updated successfully!");
                refreshTable();
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        deleteBtn.setOnAction(e -> {
            BudgetViewModel sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { 
                warn("Please select a budget to delete."); 
                return; 
            }
            if (confirm("Delete budget for " + sel.getCategoryName() + " (" + sel.getPeriod() + ")?")) {
                try {
                    budgetService.deleteBudget(sel.getBudget().getId());
                    info("Budget deleted successfully!");
                    refreshTable();
                } catch (Exception ex) { error(ex.getMessage()); }
            }
        });

        refreshBtn.setOnAction(e -> refreshTable());

        // Initial load
        refreshTable();
    }

    private void refreshTable() {
        List<Budget> budgets = budgetService.getAll();
        
        // Convert to view models with spending information
        List<BudgetViewModel> viewModels = budgets.stream().map(budget -> {
            Category cat = categoryService.getById(budget.getCategoryId());
            String categoryName = cat != null ? cat.getName() : "Unknown";
            double spent = budgetService.computeCurrentAmount(budget.getCategoryId(), budget.getPeriod());
            return new BudgetViewModel(budget, categoryName, spent);
        }).collect(Collectors.toList());
        
        table.setItems(FXCollections.observableArrayList(viewModels));
    }

    private void info(String msg) { 
        new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK).showAndWait(); 
    }
    
    private void error(String msg) { 
        new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait(); 
    }
    
    private void warn(String msg) { 
        new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait(); 
    }
    
    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
