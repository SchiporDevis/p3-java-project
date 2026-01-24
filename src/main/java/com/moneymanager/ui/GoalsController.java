package com.moneymanager.ui;

import com.moneymanager.model.Goal;
import com.moneymanager.model.GoalContribution;
import com.moneymanager.service.GoalContributionService;
import com.moneymanager.service.GoalService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.time.LocalDate;

public class GoalsController {

    @FXML private TableView<Goal> table;
    @FXML private TableColumn<Goal, String> colName;
    @FXML private TableColumn<Goal, String> colTarget;
    @FXML private TableColumn<Goal, String> colCurrent;

    @FXML private TextField nameField;
    @FXML private TextField targetField;
    @FXML private DatePicker deadlinePicker;
    @FXML private Button createBtn;

    @FXML private TextField contribField;
    @FXML private Button contribBtn;

    private final GoalService goalService;
    private final GoalContributionService contributionService;

    public GoalsController(GoalService goalService, GoalContributionService contributionService) {
        this.goalService = goalService;
        this.contributionService = contributionService;
    }

    @FXML
    public void initialize() {
        // Make DatePicker non-editable (calendar only)
        deadlinePicker.setEditable(false);

        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colName.prefWidthProperty().bind(table.widthProperty().multiply(0.4));
        colTarget.prefWidthProperty().bind(table.widthProperty().multiply(0.3));
        colCurrent.prefWidthProperty().bind(table.widthProperty().multiply(0.3));

        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colTarget.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f", d.getValue().getTargetAmount())));
        colCurrent.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f", d.getValue().getCurrentAmount())));
        refreshTable();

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
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        contribBtn.setOnAction(e -> {
            Goal sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { warn("Select a goal."); return; }
            try {
                GoalContribution c = new GoalContribution();
                c.setGoalId(sel.getId());
                c.setAccountId(0); // TODO: pick account
                c.setAmount(Double.parseDouble(contribField.getText()));
                c.setDate(LocalDate.now());
                contributionService.addContribution(c);
                refreshTable();
            } catch (Exception ex) { error(ex.getMessage()); }
        });
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(goalService.getAll()));
    }

    private void error(String msg) { new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK).showAndWait(); }
    private void warn(String msg) { new Alert(Alert.AlertType.WARNING, msg, ButtonType.OK).showAndWait(); }
}