package com.moneymanager.service;

import com.moneymanager.dao.*;
import com.moneymanager.model.*;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest extends DatabaseTestBase {

    private AccountService accountService;
    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;
    private CategoryDAO categoryDAO;

    private int accountId;
    private int categoryId;

    @BeforeEach
    void setup() {
        accountDAO = new AccountDAO();
        transactionDAO = new TransactionDAO();
        categoryDAO = new CategoryDAO();
        accountService = new AccountService(accountDAO, transactionDAO);

        Category c = new Category();
        c.setName("Test Category");
        c.setType(Category.TransactionType.EXPENSE);
        categoryDAO.insert(c);
        categoryId = categoryDAO.getAll().get(categoryDAO.getAll().size() - 1).getId();

        Account acc = new Account();
        acc.setName("Test Account");
        acc.setInitialBalance(1000);
        accountDAO.insert(acc);
        accountId = accountDAO.getAll().get(accountDAO.getAll().size() - 1).getId();
    }

    @Test
    void computeCurrentBalance_shouldIncludeTransactions() {
        Transaction t = new Transaction();
        t.setAccountId(accountId);
        t.setCategoryId(categoryId);
        t.setAmount(200);
        t.setDate(LocalDate.now());
        t.setType(Transaction.TransactionType.EXPENSE);
        t.setTransfer(false);

        transactionDAO.insert(t);

        double balance = accountService.getCurrentBalance(accountId);
        assertEquals(1200, balance, 0.001);
    }

    @AfterEach
    void cleanup() throws Exception {
        try (Connection c = DatabaseManager.getConnection();
             Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM transactions");
            s.executeUpdate("DELETE FROM accounts");
            s.executeUpdate("DELETE FROM categories");
        }
    }
}
