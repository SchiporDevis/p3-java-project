package com.moneymanager.ui;

import com.moneymanager.model.Goal;
import com.moneymanager.model.GoalContribution;
import com.moneymanager.service.GoalContributionService;
import com.moneymanager.service.GoalService;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

public class GoalsView extends BorderPane {

    private final GoalService goalService;
    private final GoalContributionService contributionService;
    private final TableView<Goal> table;

    public GoalsView(GoalService goalService, GoalContributionService contributionService) {
        this.goalService = goalService;
        this.contributionService = contributionService;

        setPadding(new Insets(16));
        Label title = new Label("Goals");
        title.getStyleClass().add("label-title");
        setTop(title);

        table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Goal, String> colName = new TableColumn<>("Name");
        colName.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue().getName()));

        TableColumn<Goal, String> colTarget = new TableColumn<>("Target");
        colTarget.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", d.getValue().getTargetAmount())));

        TableColumn<Goal, String> colCurrent = new TableColumn<>("Current");
        colCurrent.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(String.format("%.2f", d.getValue().getCurrentAmount())));

        table.getColumns().addAll(colName, colTarget, colCurrent);
        refreshTable();
        setCenter(table);

        VBox form = new VBox(8);
        form.setPadding(new Insets(12));
        form.getStyleClass().add("card");

        TextField nameField = new TextField();
        nameField.setPromptText("Goal name");

        TextField targetField = new TextField();
        targetField.setPromptText("Target amount");

        DatePicker deadlinePicker = new DatePicker();

        Button createBtn = new Button("Create Goal");
        createBtn.getStyleClass().add("button-success");
        createBtn.setOnAction(e -> {
            try {
                Goal g = new Goal();
                g.setName(nameField.getText());
                g.setTargetAmount(Double.parseDouble(targetField.getText()));
                g.setCurrentAmount(0);
                g.setCreatedAt(LocalDate.now());
                g.setDeadline(deadlinePicker.getValue());
                goalService.createGoal(g);
                refreshTable();
                nameField.clear();
                targetField.clear();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK).showAndWait();
            }
        });

        TextField contribField = new TextField();
        contribField.setPromptText("Contribution amount");

        Button contribBtn = new Button("Add Contribution to Selected");
        contribBtn.setOnAction(e -> {
            Goal sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { new Alert(Alert.AlertType.WARNING, "Select a goal.").showAndWait(); return; }
            try {
                GoalContribution c = new GoalContribution();
                c.setGoalId(sel.getId());
                c.setAccountId(0); // Optional: hook to selected account later
                c.setAmount(Double.parseDouble(contribField.getText()));
                c.setDate(LocalDate.now());
                contributionService.addContribution(c);
                refreshTable();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, ex.getMessage(), ButtonType.OK).showAndWait();
            }
        });

        HBox actions = new HBox(8, createBtn, contribField, contribBtn);
        form.getChildren().addAll(new Label("Manage Goals"), nameField, targetField, deadlinePicker, actions);
        setRight(form);
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(goalService.getAll()));
    }
}
