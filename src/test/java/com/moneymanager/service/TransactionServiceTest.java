package com.moneymanager.service;

import com.moneymanager.dao.*;
import com.moneymanager.model.*;
import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TransactionServiceTest extends DatabaseTestBase {

    private TransactionService transactionService;
    private TransactionDAO transactionDAO;
    private CategoryDAO categoryDAO;
    private AccountDAO accountDAO;

    private int accountId;
    private int categoryId;

    @BeforeEach
    void setup() {
        transactionDAO = new TransactionDAO();
        categoryDAO = new CategoryDAO();
        accountDAO = new AccountDAO();

        transactionService = new TransactionService(transactionDAO, categoryDAO);

        Category c = new Category();
        c.setName("Food");
        c.setType(Category.TransactionType.EXPENSE);
        categoryDAO.insert(c);
        categoryId = categoryDAO.getAll().get(categoryDAO.getAll().size() - 1).getId();

        Account acc = new Account();
        acc.setName("Account");
        acc.setInitialBalance(500);
        accountDAO.insert(acc);
        accountId = accountDAO.getAll().get(accountDAO.getAll().size() - 1).getId();
    }

    @Test
    void createTransaction_shouldPersist() {
        Transaction t = new Transaction();
        t.setAccountId(accountId);
        t.setCategoryId(categoryId);
        t.setAmount(100);
        t.setDate(LocalDate.now());
        t.setType(Transaction.TransactionType.EXPENSE);
        t.setTransfer(false);

        transactionService.createTransaction(t);

        List<Transaction> list = transactionService.getTransactionsForAccount(accountId);
        assertEquals(1, list.size());
        assertEquals(100, list.get(0).getAmount(), 0.001);
    }

    @Test
    void createTransaction_negativeAmount_shouldFail() {
        Transaction t = new Transaction();
        t.setAccountId(accountId);
        t.setCategoryId(categoryId);
        t.setAmount(-50);

        assertThrows(IllegalArgumentException.class,
                () -> transactionService.createTransaction(t));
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
