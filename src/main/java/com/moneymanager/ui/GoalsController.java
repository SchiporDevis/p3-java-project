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
    @FXML private TableColumn<Goal, String> colRemaining;
    @FXML private TableColumn<Goal, String> colProgress;
    @FXML private TableColumn<Goal, String> colDeadline;
    @FXML private TableColumn<Goal, String> colStatus;

    @FXML private TextField nameField;
    @FXML private TextField targetField;
    @FXML private DatePicker deadlinePicker;
    @FXML private Button createBtn;

    @FXML private TextField contribField;
    @FXML private Button contribBtn;
    @FXML private Button deleteBtn;
    @FXML private Button refreshBtn;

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
        
        // Set default date to current date
        deadlinePicker.setValue(LocalDate.now());

        // Setup table columns with proportional widths
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        colName.prefWidthProperty().bind(table.widthProperty().multiply(0.20));
        colTarget.prefWidthProperty().bind(table.widthProperty().multiply(0.12));
        colCurrent.prefWidthProperty().bind(table.widthProperty().multiply(0.12));
        colRemaining.prefWidthProperty().bind(table.widthProperty().multiply(0.12));
        colProgress.prefWidthProperty().bind(table.widthProperty().multiply(0.13));
        colDeadline.prefWidthProperty().bind(table.widthProperty().multiply(0.15));
        colStatus.prefWidthProperty().bind(table.widthProperty().multiply(0.16));

        // Setup cell value factories
        colName.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));
        colTarget.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f", d.getValue().getTargetAmount())));
        colCurrent.setCellValueFactory(d -> new SimpleStringProperty(String.format("%.2f", d.getValue().getCurrentAmount())));
        colRemaining.setCellValueFactory(d -> {
            double remaining = d.getValue().getTargetAmount() - d.getValue().getCurrentAmount();
            return new SimpleStringProperty(String.format("%.2f", remaining));
        });
        colProgress.setCellValueFactory(d -> {
            double progress = (d.getValue().getCurrentAmount() / d.getValue().getTargetAmount()) * 100;
            return new SimpleStringProperty(String.format("%.1f%%", Math.min(progress, 100)));
        });
        colDeadline.setCellValueFactory(d -> {
            LocalDate deadline = d.getValue().getDeadline();
            return new SimpleStringProperty(deadline != null ? deadline.toString() : "No deadline");
        });
        colStatus.setCellValueFactory(d -> {
            Goal goal = d.getValue();
            double progress = (goal.getCurrentAmount() / goal.getTargetAmount()) * 100;
            String status;
            
            if (progress >= 100) {
                status = "✓ COMPLETED";
            } else if (progress >= 75) {
                status = "Almost There!";
            } else if (progress >= 50) {
                status = "In Progress";
            } else if (progress >= 25) {
                status = "Started";
            } else {
                status = "Just Started";
            }
            
            return new SimpleStringProperty(status);
        });

        // Apply color-coded row styling based on goal completion
        table.setRowFactory(tv -> {
            TableRow<Goal> row = new TableRow<>() {
                @Override
                protected void updateItem(Goal item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setStyle("");
                    } else {
                        double progress = (item.getCurrentAmount() / item.getTargetAmount()) * 100;
                        
                        if (progress >= 100) {
                            // GREEN for completed goals
                            setStyle("-fx-background-color: #ccffcc; -fx-text-fill: #006600; -fx-font-weight: bold;");
                        } else if (progress >= 75) {
                            // LIGHT GREEN for almost complete (75%+)
                            setStyle("-fx-background-color: #e6ffe6; -fx-text-fill: #009900;");
                        } else if (progress >= 50) {
                            // LIGHT BLUE for good progress (50%+)
                            setStyle("-fx-background-color: #e6f3ff; -fx-text-fill: #0066cc;");
                        } else if (progress >= 25) {
                            // LIGHT YELLOW for started (25%+)
                            setStyle("-fx-background-color: #ffffcc; -fx-text-fill: #666600;");
                        } else {
                            // LIGHT GRAY for just started
                            setStyle("-fx-background-color: #f5f5f5;");
                        }
                    }
                }
            };
            return row;
        });

        // Button handlers
        createBtn.setOnAction(e -> {
            try {
                Goal g = new Goal();
                g.setName(nameField.getText());
                g.setTargetAmount(Double.parseDouble(targetField.getText()));
                g.setCurrentAmount(0);
                g.setCreatedAt(LocalDate.now());
                g.setDeadline(deadlinePicker.getValue());
                goalService.createGoal(g);
                info("Goal created successfully!");
                refreshTable();
                nameField.clear();
                targetField.clear();
                deadlinePicker.setValue(LocalDate.now());
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        contribBtn.setOnAction(e -> {
            Goal sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { 
                warn("Please select a goal to add contribution."); 
                return; 
            }
            try {
                double contribAmount = Double.parseDouble(contribField.getText());
                if (contribAmount <= 0) {
                    throw new IllegalArgumentException("Contribution amount must be positive.");
                }
                
                GoalContribution c = new GoalContribution();
                c.setGoalId(sel.getId());
                c.setAccountId(1); // Default account - TODO: let user select
                c.setAmount(contribAmount);
                c.setDate(LocalDate.now());
                contributionService.addContribution(c);
                
                // Check if goal is now completed
                Goal updatedGoal = goalService.getById(sel.getId());
                if (updatedGoal.getCurrentAmount() >= updatedGoal.getTargetAmount()) {
                    info("🎉 Congratulations! Goal '" + updatedGoal.getName() + "' is now COMPLETE!");
                } else {
                    info("Contribution added successfully!");
                }
                
                refreshTable();
                contribField.clear();
            } catch (Exception ex) { error(ex.getMessage()); }
        });

        deleteBtn.setOnAction(e -> {
            Goal sel = table.getSelectionModel().getSelectedItem();
            if (sel == null) { 
                warn("Please select a goal to delete."); 
                return; 
            }
            if (confirm("Delete goal '" + sel.getName() + "'?\nThis action cannot be undone.")) {
                try {
                    goalService.deleteGoal(sel.getId());
                    info("Goal deleted successfully!");
                    refreshTable();
                } catch (Exception ex) { error(ex.getMessage()); }
            }
        });

        refreshBtn.setOnAction(e -> refreshTable());

        // Initial load
        refreshTable();
    }

    private void refreshTable() {
        table.setItems(FXCollections.observableArrayList(goalService.getAll()));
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
