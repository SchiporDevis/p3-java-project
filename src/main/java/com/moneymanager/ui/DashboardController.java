package com.moneymanager.ui;

import com.moneymanager.model.Transaction;
import com.moneymanager.service.AccountService;
import com.moneymanager.service.BudgetService;
import com.moneymanager.service.GoalService;
import com.moneymanager.service.TransactionService;
import com.moneymanager.util.FormatUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Insets;

import java.time.LocalDate;
import java.util.List;

public class DashboardController {

    @FXML private GridPane cards;
    @FXML private DatePicker fromPicker;
    @FXML private DatePicker toPicker;
    @FXML private Button applyPeriodBtn;

    @FXML private TableView<Transaction> recentTable;
    @FXML private TableColumn<Transaction, String> colType;
    @FXML private TableColumn<Transaction, String> colAmount;
    @FXML private TableColumn<Transaction, String> colDate;
    @FXML private TableColumn<Transaction, String> colAccount;
    @FXML private TableColumn<Transaction, String> colDesc;

    private final AccountService accountService;
    private final TransactionService transactionService;
    private final BudgetService budgetService;
    private final GoalService goalService;

    public DashboardController(AccountService accountService,
                               TransactionService transactionService,
                               BudgetService budgetService,
                               GoalService goalService) {
        this.accountService = accountService;
        this.transactionService = transactionService;
        this.budgetService = budgetService;
        this.goalService = goalService;
    }

    @FXML
    public void initialize() {
        // Make DatePickers non-editable (calendar only)
        fromPicker.setEditable(false);
        toPicker.setEditable(false);
        
        // Set default dates to current date
        fromPicker.setValue(LocalDate.now());
        toPicker.setValue(LocalDate.now());

        // Recent table columns with proportional widths
        recentTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colType.prefWidthProperty().bind(recentTable.widthProperty().multiply(0.12));
        colAmount.prefWidthProperty().bind(recentTable.widthProperty().multiply(0.15));
        colDate.prefWidthProperty().bind(recentTable.widthProperty().multiply(0.15));
        colAccount.prefWidthProperty().bind(recentTable.widthProperty().multiply(0.13));
        colDesc.prefWidthProperty().bind(recentTable.widthProperty().multiply(0.45));

        colType.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getType().name()));
        colAmount.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", d.getValue().getAmount())));
        colDate.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getDate().toString()));
        colAccount.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.valueOf(d.getValue().getAccountId())));
        colDesc.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getDescription() == null ? "" : d.getValue().getDescription()));

        applyPeriodBtn.setOnAction(e -> refresh());
        refresh();
    }

    private void refresh() {
        cards.getChildren().clear();

        LocalDate from = fromPicker.getValue();
        LocalDate to = toPicker.getValue();

        int accountsCount = accountService.getAll().size();
        double totalInitial = accountService.getAll().stream().mapToDouble(a -> a.getInitialBalance()).sum();
        double totalCurrent = accountService.getAll().stream()
                .mapToDouble(a -> accountService.getCurrentBalance(a.getId()))
                .sum();

        double income = transactionService.sumIncome(from, to);
        double expenses = transactionService.sumExpenses(from, to);
        double netSavings = income - expenses;
        double savingsPercent = income > 0 ? (netSavings / income) * 100.0 : 0;

        // 3 columns layout for better visibility
        int col = 0, row = 0;
        cards.add(card("Accounts", String.valueOf(accountsCount)), col++, row);
        cards.add(card("Initial Total", FormatUtils.formatCurrency(totalInitial)), col++, row);
        cards.add(card("Current Total", FormatUtils.formatCurrency(totalCurrent)), col++, row);
        
        col = 0; row++;
        cards.add(card("Income" + periodLabel(from, to), FormatUtils.formatCurrency(income)), col++, row);
        cards.add(card("Expenses" + periodLabel(from, to), FormatUtils.formatCurrency(expenses)), col++, row);
        cards.add(card("Net Savings" + periodLabel(from, to), FormatUtils.formatCurrency(netSavings)), col++, row);
        
        col = 0; row++;
        cards.add(card("Savings %" + periodLabel(from, to), String.format("%.2f%%", savingsPercent)), col++, row);

        // Recent transactions (show latest 10)
        List<Transaction> recent = transactionService.getRecent(10);
        recentTable.setItems(javafx.collections.FXCollections.observableArrayList(recent));
    }

    private String periodLabel(LocalDate from, LocalDate to) {
        if (from == null && to == null) return " (All time)";
        return " (" + (from != null ? from.toString() : "...") + " to " + (to != null ? to.toString() : "...") + ")";
    }

    private VBox card(String header, String value) {
        VBox box = new VBox();
        box.getStyleClass().add("card");
        box.setPadding(new Insets(16));
        box.setSpacing(8);

        Label h = new Label(header);
        h.getStyleClass().add("label-subtitle");
        Label v = new Label(value);
        v.getStyleClass().add("label-title");

        box.getChildren().addAll(h, v);
        return box;
    }
}