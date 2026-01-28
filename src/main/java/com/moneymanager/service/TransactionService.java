package com.moneymanager.service;

import com.moneymanager.dao.CategoryDAO;
import com.moneymanager.dao.TransactionDAO;
import com.moneymanager.model.Transaction;
import com.moneymanager.model.Transaction.TransactionType;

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

    public List<Transaction> getAll() {
        return transactionDAO.getAll();
    }

    public List<Transaction> getRecent(int limit) {
        return transactionDAO.getRecent(limit);
    }

    public double sumIncome(LocalDate start, LocalDate end) {
        return transactionDAO.sumByType(TransactionType.INCOME, start, end);
    }

    public double sumExpenses(LocalDate start, LocalDate end) {
        return transactionDAO.sumByType(TransactionType.EXPENSE, start, end);
    }

    /**
     * Deletes a transaction by ID.
     *
     * @param id transaction identifier
     * @throws IllegalArgumentException if transaction not found
     */
    public void deleteTransaction(int id) {
        transactionDAO.delete(id);
    }
}