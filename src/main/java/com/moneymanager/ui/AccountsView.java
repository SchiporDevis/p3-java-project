package com.moneymanager.ui;

import com.moneymanager.model.Account;
import com.moneymanager.service.AccountService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Accounts management view: list, add, update, delete.
 */
public class AccountsView extends BorderPane {

    private final AccountService accountService;
    private final TableView<Account> table;

    public AccountsView(AccountService accountService) {
        this.accountService = accountService;

        setPadding(new Insets(16));

        Label title = new Label("Accounts");
        title.getStyleClass().add("label-title");
        setTop(title);

        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Account, Number> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(d -> new javafx.beans.property.SimpleIntegerProperty(d.getValue().getId()));

        TableColumn<Account, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getName()));

        TableColumn<Account, String> colInit = new TableColumn<>("Initial");
        colInit.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", d.getValue().getInitialBalance())));

        table.getColumns().addAll(colId, colName, colInit);
        refreshTable();
        setCenter(table);

        // Form for add/update
        VBox form = new VBox(8);
        form.setPadding(new Insets(12));
        form.getStyleClass().add("card");

        TextField nameField = new TextField();
        nameField.setPromptText("Account name");

        TextField initialField = new TextField();
        initialField.setPromptText("Initial balance");

        Button addBtn = new Button("Add");
        addBtn.getStyleClass().add("button-success");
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
                new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK).showAndWait();
            }
        });

        Button updateBtn = new Button("Update Selected");
        updateBtn.setOnAction(e -> {
            Account sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { new Alert(Alert.AlertType.WARNING, "Select an account.").showAndWait(); return; }
            try {
                sel.setName(nameField.getText().isBlank()? sel.getName() : nameField.getText());
                if (!initialField.getText().isBlank()) sel.setInitialBalance(Double.parseDouble(initialField.getText()));
                accountService.updateAccount(sel);
                refreshTable();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK).showAndWait();
            }
        });

        Button delBtn = new Button("Delete Selected");
        delBtn.getStyleClass().add("button-danger");
        delBtn.setOnAction(e -> {
            Account sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { new Alert(Alert.AlertType.WARNING, "Select an account.").showAndWait(); return; }
            if (confirm("Delete account '" + sel.getName() + "' ?")) {
                try {
                    accountService.deleteAccount(sel.getId());
                    refreshTable();
                } catch (Exception ex) {
                    new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK).showAndWait();
                }
            }
        });

        HBox actions = new HBox(8, addBtn, updateBtn, delBtn);
        form.getChildren().addAll(new Label("Manage Account"), nameField, initialField, actions);
        setRight(form);
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(accountService.getAll()));
    }

    private boolean confirm(String msg) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION, msg, ButtonType.YES, ButtonType.NO);
        return a.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }
}
