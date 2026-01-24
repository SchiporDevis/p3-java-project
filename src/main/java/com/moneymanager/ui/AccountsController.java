package com.moneymanager.ui;

import com.moneymanager.model.Account;
import com.moneymanager.service.AccountService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class AccountsController {

    @FXML private TableView<Account> table;
    @FXML private TableColumn<Account, Number> colId;
    @FXML private TableColumn<Account, String> colName;
    @FXML private TableColumn<Account, String> colInit;

    @FXML private TextField nameField;
    @FXML private TextField initialField;
    @FXML private Button addBtn;
    @FXML private Button updateBtn;
    @FXML private Button delBtn;

    private final AccountService accountService;

    public AccountsController(AccountService accountService) {
        this.accountService = accountService;
    }

    @FXML
    public void initialize() {
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colId.prefWidthProperty().bind(table.widthProperty().multiply(0.1));
        colName.prefWidthProperty().bind(table.widthProperty().multiply(0.5));
        colInit.prefWidthProperty().bind(table.widthProperty().multiply(0.4));

        colId.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getId()));
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colInit.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f", d.getValue().getInitialBalance())));
        refreshTable();

        addBtn.setOnAction(e -> {
            try {
                Account a = new Account();
                a.setName(nameField.getText());
                a.setInitialBalance(Double.parseDouble(initialField.getText()));
                accountService.addAccount(a);
                refreshTable();
                nameField.clear();
                initialField.clear();
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        updateBtn.setOnAction(e -> {
            Account sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showWarn("Select an account."); return; }
            try {
                sel.setName(nameField.getText().isBlank()? sel.getName() : nameField.getText());
                if (!initialField.getText().isBlank()) sel.setInitialBalance(Double.parseDouble(initialField.getText()));
                accountService.updateAccount(sel);
                refreshTable();
            } catch (Exception ex) {
                showError(ex.getMessage());
            }
        });

        delBtn.setOnAction(e -> {
            Account sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { showWarn("Select an account."); return; }
            if (confirm("Delete account '" + sel.getName() + "' ?")) {
                try {
                    accountService.deleteAccount(sel.getId());
                    refreshTable();
                } catch (Exception ex) {
                    showError(ex.getMessage());
                }
            }
        });
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(accountService.getAll()));
    }

    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    private void showError(String msg) { new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait(); }
    private void showWarn(String msg) { new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait(); }
}