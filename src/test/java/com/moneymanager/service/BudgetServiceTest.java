package com.moneymanager.service;

import com.moneymanager.dao.*;
import com.moneymanager.model.*;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;

class BudgetServiceTest extends DatabaseTestBase {

    private BudgetService budgetService;
    private BudgetDAO budgetDAO;
    private TransactionDAO transactionDAO;
    private CategoryDAO categoryDAO;
    private AccountDAO accountDAO;

    private int categoryId;
    private int accountId;

    @BeforeEach
    void setup() {
        budgetDAO = new BudgetDAO();
        transactionDAO = new TransactionDAO();
        categoryDAO = new CategoryDAO();
        accountDAO = new AccountDAO();

        budgetService = new BudgetService(budgetDAO, transactionDAO, categoryDAO);

        Category c = new Category();
        c.setName("Utilities");
        c.setType(Category.TransactionType.EXPENSE);
        categoryDAO.insert(c);
        categoryId = categoryDAO.getAll().get(categoryDAO.getAll().size() - 1).getId();

        Account acc = new Account();
        acc.setName("Main");
        acc.setInitialBalance(1000);
        accountDAO.insert(acc);
        accountId = accountDAO.getAll().get(accountDAO.getAll().size() - 1).getId();
    }

    @Test
    void computeRemainingBudget_shouldWork() {
        YearMonth period = YearMonth.now();
        budgetService.createBudget(categoryId, 500, period);

        Transaction t = new Transaction();
        t.setAccountId(accountId);
        t.setCategoryId(categoryId);
        t.setAmount(150);
        t.setDate(LocalDate.now());
        t.setType(Transaction.TransactionType.EXPENSE);
        t.setTransfer(false);

        transactionDAO.insert(t);

        double spent = budgetService.computeCurrentAmount(categoryId, period);
        double remaining = budgetService.computeRemaining(categoryId, period);

        assertEquals(150, spent, 0.001);
        assertEquals(350, remaining, 0.001);
    }

    @AfterEach
    void cleanup() throws Exception {
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM transactions");
            s.executeUpdate("DELETE FROM budgets");
            s.executeUpdate("DELETE FROM accounts");
            s.executeUpdate("DELETE FROM categories");
        }
    }
}
