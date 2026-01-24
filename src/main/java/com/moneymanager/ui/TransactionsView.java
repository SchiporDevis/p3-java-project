package com.moneymanager.ui;

import com.moneymanager.model.Transaction;
import com.moneymanager.service.TransactionService;
import com.moneymanager.service.AccountService;
import com.moneymanager.service.CategoryService;
import com.moneymanager.model.Category;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

/**
 * Transactions list with basic add form.
 */
public class TransactionsView extends BorderPane {

    private final TransactionService transactionService;
    private final AccountService accountService;
    private final CategoryService categoryService;
    private final TableView<Transaction> table;
    private final ComboBox<Integer> accountSelector;

    public TransactionsView(TransactionService transactionService, AccountService accountService, CategoryService categoryService) {
        this.transactionService = transactionService;
        this.accountService = accountService;
        this.categoryService = categoryService;

        setPadding(new Insets(16));

        Label title = new Label("Transactions");
        title.getStyleClass().add("label-title");
        setTop(title);

        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Transaction, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getType().toString()));

        TableColumn<Transaction, String> colAmount = new TableColumn<>("Amount");
        colAmount.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", data.getValue().getAmount())));

        TableColumn<Transaction, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(data -> new javafx.beans.property.SimpleStringProperty(data.getValue().getDate().toString()));

        table.getColumns().addAll(colType, colAmount, colDate);
        setCenter(table);

        // Account selector
        accountSelector = new ComboBox<>();
        accountSelector.setPromptText("Select Account ID");
        accountSelector.setItems(FXCollections.observableArrayList(
                accountService.getAll().stream().map(a -> a.getId()).toList()
        ));
        accountSelector.valueProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) refreshTable(newV);
        });

        // Simple add form
        VBox form = new VBox(8);
        form.setPadding(new Insets(12));
        form.getStyleClass().add("card");

        ComboBox<Transaction.TransactionType> typeBox = new ComboBox<>(FXCollections.observableArrayList(Transaction.TransactionType.values()));
        typeBox.setPromptText("Type");

        ComboBox<Category> categoryBox = new ComboBox<>(FXCollections.observableArrayList(categoryService.getAll()));
        categoryBox.setPromptText("Category");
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

        TextField amountField = new TextField();
        amountField.setPromptText("Amount");

        DatePicker datePicker = new DatePicker(LocalDate.now());

        Button addBtn = new Button("Add");
        addBtn.getStyleClass().add("button-success");
        addBtn.setOnAction(e -> {
            try {
                Integer accountId = accountSelector.getValue();
                if (accountId == null) {
                    throw new IllegalArgumentException("Please select an account ID first.");
                }
                Transaction t = new Transaction();
                t.setType(typeBox.getValue());
                t.setAmount(Double.parseDouble(amountField.getText()));
                t.setDate(datePicker.getValue());
                t.setAccountId(accountId);
                if (categoryBox.getValue() == null) throw new IllegalArgumentException("Select category");
                t.setCategoryId(categoryBox.getValue().getId());
                transactionService.createTransaction(t);
                refreshTable(accountId);
                amountField.clear();
                typeBox.setValue(null);
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK);
                alert.showAndWait();
            }
        });

        HBox actions = new HBox(8, accountSelector, addBtn);
        form.getChildren().addAll(new Label("Add Transaction"), typeBox, categoryBox, amountField, datePicker, actions);
        setRight(form);
    }

    private void refreshTable(int accountId) {
        table.setItems(FXCollections.observableArrayList(transactionService.getTransactionsForAccount(accountId)));
    }
}