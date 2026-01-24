package com.moneymanager.ui;

import com.moneymanager.model.Account;
import com.moneymanager.model.Category;
import com.moneymanager.model.Transaction;
import com.moneymanager.service.AccountService;
import com.moneymanager.service.CategoryService;
import com.moneymanager.service.TransactionService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class TransactionsController {

    @FXML private TableView<Transaction> table;
    @FXML private TableColumn<Transaction, String> colType;
    @FXML private TableColumn<Transaction, String> colAmount;
    @FXML private TableColumn<Transaction, String> colDate;
    @FXML private TableColumn<Transaction, String> colDescription;

    @FXML private ComboBox<Account> accountSelector;
    @FXML private ComboBox<Transaction.TransactionType> typeBox;
    @FXML private ComboBox<Category> categoryBox;
    @FXML private TextField amountField;
    @FXML private DatePicker datePicker;
    @FXML private TextField descriptionField;
    @FXML private Button addBtn;

    private final TransactionService transactionService;
    private final AccountService accountService;
    private final CategoryService categoryService;

    public TransactionsController(TransactionService transactionService,
                                  AccountService accountService,
                                  CategoryService categoryService) {
        this.transactionService = transactionService;
        this.accountService = accountService;
        this.categoryService = categoryService;
    }

    @FXML
    public void initialize() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colType.prefWidthProperty().bind(table.widthProperty().multiply(0.18));
        colAmount.prefWidthProperty().bind(table.widthProperty().multiply(0.18));
        colDate.prefWidthProperty().bind(table.widthProperty().multiply(0.22));
        colDescription.prefWidthProperty().bind(table.widthProperty().multiply(0.42));

        colType.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getType().toString()));
        colAmount.setCellValueFactory(data -> new SimpleStringProperty(String.format("%.2f", data.getValue().getAmount())));
        colDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate().toString()));
        colDescription.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription() == null ? "" : data.getValue().getDescription()));

        // Make DatePicker non-editable (calendar only)
        datePicker.setEditable(false);

        // Setup account selector with Account objects, display name
        accountSelector.setItems(FXCollections.observableArrayList(accountService.getAll()));
        accountSelector.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Account item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        accountSelector.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Account item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });

        // Setup category selector with Category objects, display name
        categoryBox.setItems(FXCollections.observableArrayList(categoryService.getAll()));
        categoryBox.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });
        categoryBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Category item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getName());
            }
        });

        typeBox.setItems(FXCollections.observableArrayList(Transaction.TransactionType.values()));

        accountSelector.valueProperty().addListener((obs, o, n) -> {
            if (n != null) refreshTable(n.getId());
        });

        // Select first account by default and trigger table load
        if (!accountSelector.getItems().isEmpty()) {
            accountSelector.setValue(accountSelector.getItems().get(0));
            // Manually trigger refresh since setValue might not fire listener immediately
            refreshTable(accountSelector.getItems().get(0).getId());
        }

        addBtn.setOnAction(e -> {
            try {
                Account selectedAccount = accountSelector.getValue();
                if (selectedAccount == null) throw new IllegalArgumentException("Select account");
                
                Transaction t = new Transaction();
                t.setType(typeBox.getValue());
                t.setAmount(Double.parseDouble(amountField.getText()));
                t.setDate(datePicker.getValue() != null ? datePicker.getValue() : LocalDate.now());
                t.setAccountId(selectedAccount.getId());
                if (categoryBox.getValue() == null) throw new IllegalArgumentException("Select category");
                t.setCategoryId(categoryBox.getValue().getId());
                t.setDescription(descriptionField.getText().isBlank() ? null : descriptionField.getText());
                
                transactionService.createTransaction(t);
                refreshTable(selectedAccount.getId());
                amountField.clear();
                typeBox.setValue(null);
                categoryBox.setValue(null);
                descriptionField.clear();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK).showAndWait();
            }
        });
    }

    private void refreshTable(int accountId) {
        table.setItems(FXCollections.observableArrayList(transactionService.getTransactionsForAccount(accountId)));
    }
}