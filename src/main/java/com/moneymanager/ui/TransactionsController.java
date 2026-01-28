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
    @FXML private TableColumn<Transaction, String> colDate;
    @FXML private TableColumn<Transaction, String> colType;
    @FXML private TableColumn<Transaction, String> colCategory;
    @FXML private TableColumn<Transaction, String> colAccount;
    @FXML private TableColumn<Transaction, String> colAmount;
    @FXML private TableColumn<Transaction, String> colDescription;

    @FXML private ComboBox<Account> accountSelector;
    @FXML private ComboBox<Transaction.TransactionType> typeBox;
    @FXML private ComboBox<Category> categoryBox;
    @FXML private TextField amountField;
    @FXML private DatePicker datePicker;
    @FXML private TextField descriptionField;
    @FXML private Button addBtn;
    @FXML private Button deleteBtn;
    @FXML private Button refreshBtn;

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
        colDate.prefWidthProperty().bind(table.widthProperty().multiply(0.15));
        colType.prefWidthProperty().bind(table.widthProperty().multiply(0.13));
        colCategory.prefWidthProperty().bind(table.widthProperty().multiply(0.17));
        colAccount.prefWidthProperty().bind(table.widthProperty().multiply(0.15));
        colAmount.prefWidthProperty().bind(table.widthProperty().multiply(0.13));
        colDescription.prefWidthProperty().bind(table.widthProperty().multiply(0.27));

        colDate.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate().toString()));
        colType.setCellValueFactory(data -> {
            String icon = data.getValue().getType() == Transaction.TransactionType.INCOME ? "💰" : "📉";
            return new SimpleStringProperty(icon + " " + data.getValue().getType().toString());
        });
        colCategory.setCellValueFactory(data -> {
            Category cat = categoryService.getById(data.getValue().getCategoryId());
            return new SimpleStringProperty(cat != null ? cat.getName() : "Unknown");
        });
        colAccount.setCellValueFactory(data -> {
            Account acc = accountService.getById(data.getValue().getAccountId());
            return new SimpleStringProperty(acc != null ? acc.getName() : "Unknown");
        });
        colAmount.setCellValueFactory(data -> new SimpleStringProperty(String.format("%.2f", data.getValue().getAmount())));
        colDescription.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDescription() == null ? "" : data.getValue().getDescription()));

        // Apply color-coded row styling based on transaction type
        table.setRowFactory(tv -> {
            TableRow<Transaction> row = new TableRow<>() {
                @Override
                protected void updateItem(Transaction item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setStyle("");
                    } else {
                        if (item.getType() == Transaction.TransactionType.INCOME) {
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

        // Make DatePicker non-editable (calendar only)
        datePicker.setEditable(false);
        
        // Set default date to current date
        datePicker.setValue(LocalDate.now());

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
                info("Transaction added successfully!");
                refreshTable(selectedAccount.getId());
                amountField.clear();
                typeBox.setValue(null);
                categoryBox.setValue(null);
                descriptionField.clear();
                datePicker.setValue(LocalDate.now());
            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });

        deleteBtn.setOnAction(e -> {
            Transaction sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { 
                warn("Please select a transaction to delete."); 
                return; 
            }
            if (confirm("Delete this transaction?\n" + 
                       String.format("%.2f %s - %s", sel.getAmount(), sel.getType(), sel.getDescription()))) {
                try {
                    transactionService.deleteTransaction(sel.getId());
                    info("Transaction deleted!");
                    if (accountSelector.getValue() != null) {
                        refreshTable(accountSelector.getValue().getId());
                    }
                } catch (Exception ex) { 
                    error(ex.getMessage()); 
                }
            }
        });

        refreshBtn.setOnAction(e -> {
            if (accountSelector.getValue() != null) {
                refreshTable(accountSelector.getValue().getId());
            }
        });
    }

    private void refreshTable(int accountId) {
        table.setItems(FXCollections.observableArrayList(transactionService.getTransactionsForAccount(accountId)));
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
