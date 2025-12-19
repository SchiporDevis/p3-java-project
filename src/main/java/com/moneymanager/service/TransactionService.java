package com.moneymanager.service;

import com.moneymanager.dao.CategoryDAO;
import com.moneymanager.dao.TransactionDAO;
import com.moneymanager.model.Transaction;

import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for {@link Transaction}.
 * Handles validation and business rules before database operations.
 */
public class TransactionService {

    private final TransactionDAO transactionDAO;
    private final CategoryDAO categoryDAO;

    public TransactionService(TransactionDAO transactionDAO, CategoryDAO categoryDAO) {
        this.transactionDAO = transactionDAO;
        this.categoryDAO = categoryDAO;
    }

    /**
     * Creates and stores a new transaction after validation.
     *
     * @param t transaction to be created
     * @throws IllegalArgumentException if validation fails
     */
    public void createTransaction(Transaction t) {

        if (t.getAmount() <= 0) {
            throw new IllegalArgumentException("Transaction amount must be positive");
        }

        if (t.getDate() == null) {
            t.setDate(LocalDate.now());
        }

        if (!categoryDAO.exists(t.getCategoryId())) {
            throw new IllegalArgumentException("Category does not exist");
        }

        if (t.getType() == null) {
            throw new IllegalArgumentException("Transaction type is required");
        }

        transactionDAO.insert(t);
    }

    /**
     * Returns all transactions for a given account.
     *
     * @param accountId account identifier
     * @return list of transactions
     */
    public List<Transaction> getTransactionsForAccount(int accountId) {
        return transactionDAO.getByAccount(accountId);
    }

    /**
     * Computes the current balance for an account.
     *
     * @param accountId account identifier
     * @return total transaction amount
     */
    public double computeAccountTotal(int accountId) {
        return transactionDAO.getSumForAccount(accountId);
    }
}
