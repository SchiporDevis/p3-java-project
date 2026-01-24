package com.moneymanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import com.moneymanager.dao.*;
import com.moneymanager.service.*;
import com.moneymanager.ui.MainLayoutController;
import com.moneymanager.ui.DashboardController;
import com.moneymanager.ui.TransactionsController;
import com.moneymanager.ui.AccountsController;
import com.moneymanager.ui.CategoriesController;
import com.moneymanager.ui.BudgetsController;
import com.moneymanager.ui.GoalsController;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Main JavaFX Application class for Money Manager.
 * Initializes the UI and database connection.
 */
public class MoneyManagerApp extends Application {

    // DAO instances
    private AccountDAO accountDAO;
    private BudgetDAO budgetDAO;
    private CategoryDAO categoryDAO;
    private GoalDAO goalDAO;
    private GoalContributionDAO goalContributionDAO;
    private TransactionDAO transactionDAO;

    // Service instances
    private AccountService accountService;
    private BudgetService budgetService;
    private CategoryService categoryService;
    private GoalService goalService;
    private GoalContributionService goalContributionService;
    private TransactionService transactionService;

    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialize database connection
            initializeDatabase();

            // Load MainLayout via FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainLayout.fxml"));
            loader.setControllerFactory(cls -> {
                // Controller factory to inject services
                if (cls == MainLayoutController.class) {
                    return new MainLayoutController();
                }
                if (cls == DashboardController.class) {
                    return new DashboardController(accountService, transactionService, budgetService, goalService);
                }
                if (cls == AccountsController.class) {
                    return new AccountsController(accountService);
                }
                // For other controllers, default no-arg constructor
                try { return cls.getDeclaredConstructor().newInstance(); } catch (Exception e) { throw new RuntimeException(e); }
            });
            Parent root = loader.load();
            MainLayoutController mainController = loader.getController();

            Scene mainScene = new Scene(root, 1200, 700);

            // Apply CSS styling
            try {
                String css = getClass().getResource("/application.css").toExternalForm();
                mainScene.getStylesheets().add(css);
            } catch (Exception e) {
                System.out.println("Warning: Could not load CSS file");
            }

            // Navigation - load FXML views dynamically
            mainController.addNavButton("Dashboard", () -> mainController.setContent(loadView("/fxml/DashboardView.fxml", DashboardController.class)));
            mainController.addNavButton("Transactions", () -> mainController.setContent(loadView("/fxml/TransactionsView.fxml", TransactionsController.class)));
            mainController.addNavButton("Accounts", () -> mainController.setContent(loadView("/fxml/AccountsView.fxml", AccountsController.class)));
            mainController.addNavButton("Categories", () -> mainController.setContent(loadView("/fxml/CategoriesView.fxml", CategoriesController.class)));
            mainController.addNavButton("Budgets", () -> mainController.setContent(loadView("/fxml/BudgetsView.fxml", BudgetsController.class)));
            mainController.addNavButton("Goals", () -> mainController.setContent(loadView("/fxml/GoalsView.fxml", GoalsController.class)));

            // Default content
            mainController.setContent(loadView("/fxml/DashboardView.fxml", DashboardController.class));

            primaryStage.setScene(mainScene);
            primaryStage.setTitle("Money Manager - Personal Budget Tracker");
            primaryStage.setMinWidth(1000);
            primaryStage.setMinHeight(600);
            primaryStage.setOnCloseRequest(e -> closeApplication());
            primaryStage.show();

        } catch (SQLException e) {
            showError("Database Connection Error", "Failed to connect to database: " + e.getMessage());
            System.err.println("Database connection failed: " + e);
            System.exit(1);
        } catch (Exception e) {
            showError("Application Error", "An unexpected error occurred: " + e.getMessage());
            System.err.println("Application error: " + e);
            System.exit(1);
        }
    }

    private Parent loadView(String fxmlPath, Class<?> controllerClass) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            loader.setControllerFactory(cls -> {
                if (cls == DashboardController.class) {
                    return new DashboardController(accountService, transactionService, budgetService, goalService);
                }
                if (cls == AccountsController.class) {
                    return new AccountsController(accountService);
                }
                if (cls == TransactionsController.class) {
                    return new TransactionsController(transactionService, accountService, categoryService);
                }
                if (cls == CategoriesController.class) {
                    return new CategoriesController(categoryService);
                }
                if (cls == BudgetsController.class) {
                    return new BudgetsController(budgetService, categoryService);
                }
                if (cls == GoalsController.class) {
                    return new GoalsController(goalService, goalContributionService);
                }
                try { return cls.getDeclaredConstructor().newInstance(); } catch (Exception e) { throw new RuntimeException(e); }
            });
            return loader.load();
        } catch (Exception e) {
            throw new RuntimeException("Failed to load FXML: " + fxmlPath, e);
        }
    }

    /**
     * Initializes the database connection and DAOs.
     *
     * @throws SQLException if database connection fails
     */
    private void initializeDatabase() throws SQLException {
        // Configure database connection
        DatabaseManager.configure(
                "com.mysql.cj.jdbc.Driver",
                "jdbc:mysql://localhost:3306/moneymanager?useSSL=false&serverTimezone=UTC",
                "root",
                "12345678"
        );

        // Test connection
        try (Connection c = DatabaseManager.getConnection()) {
            System.out.println("✓ Database connected successfully");
        }

        // Initialize DAOs
        accountDAO = new AccountDAO();
        budgetDAO = new BudgetDAO();
        categoryDAO = new CategoryDAO();
        goalDAO = new GoalDAO();
        goalContributionDAO = new GoalContributionDAO();
        transactionDAO = new TransactionDAO();

        // Initialize Services
        accountService = new AccountService(accountDAO, transactionDAO);
        budgetService = new BudgetService(budgetDAO, transactionDAO, categoryDAO);
        categoryService = new CategoryService(categoryDAO);
        goalContributionService = new GoalContributionService(goalContributionDAO, goalDAO);
        goalService = new GoalService(goalDAO, goalContributionDAO);
        transactionService = new TransactionService(transactionDAO, categoryDAO);
    }

    /**
     * Displays an error dialog.
     *
     * @param title error title
     * @param message error message
     */
    private void showError(String title, String message) {
        System.err.println("[ERROR] " + title + ": " + message);
    }

    /**
     * Handles application shutdown.
     */
    private void closeApplication() {
        try {
            DatabaseManager.closeConnection();
            System.out.println("✓ Database connection closed");
        } catch (SQLException e) {
            System.err.println("Error closing database: " + e);
        }
        System.exit(0);
    }

    // Getters for services (can be used by UI controllers)
    public AccountService getAccountService() { return accountService; }
    public BudgetService getBudgetService() { return budgetService; }
    public CategoryService getCategoryService() { return categoryService; }
    public GoalService getGoalService() { return goalService; }
    public GoalContributionService getGoalContributionService() { return goalContributionService; }
    public TransactionService getTransactionService() { return transactionService; }

    public static void main(String[] args) {
        launch(args);
    }
}