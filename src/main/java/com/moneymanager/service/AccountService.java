package com.moneymanager.service;

import java.util.List;

import com.moneymanager.dao.*;
import com.moneymanager.model.Account;

/**
 * Service layer for {@link Account}.
 * Handles validation and business rules before database operations.
 */
public class AccountService {
	
	private final AccountDAO accountDAO;
	private final TransactionDAO transactionDAO;
	
	public AccountService(AccountDAO accountDAO, TransactionDAO transactionDAO) {
		this.accountDAO = accountDAO;
		this.transactionDAO = transactionDAO;
	}
	
	/**
     * Adds a new account after validation.
     *
     * @param account account to be added
     * @throws IllegalArgumentException if the account data is invalid
     */
	public void addAccount(Account account) {
        if (account.getName() == null || account.getName().isBlank()) {
            throw new IllegalArgumentException("Account name cannot be empty.");
        }
        accountDAO.insert(account);
    }
	
    /**
     * Updates an existing account.
     *
     * @param account account to be updated
     * @throws IllegalArgumentException if the account identifier is invalid
     */
	public void updateAccount(Account account) {
        if (account.getId() <= 0) {
            throw new IllegalArgumentException("Invalid account ID.");
        }
        accountDAO.update(account);
    }
	
    /**
     * Deletes an account by its identifier.
     *
     * @param Unique id account identifier
     * @throws IllegalArgumentException if the identifier is invalid
     */
	public void deleteAccount(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid account ID.");
        }
        accountDAO.delete(id);
    }

    /**
     * Returns an account by its identifier.
     *
     * @param id Unique account identifier
     * @return the account or null if not found
     * @throws IllegalArgumentException if the identifier is invalid
     */
    public Account getById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid account ID.");
        }
        return accountDAO.getById(id);
    }

    /**
     * Returns a list of all accounts.
     * 
     * @return list of all accounts
     */
    public List<Account> getAll() {
        return accountDAO.getAll();
    }

    /**
     * Computes the current balance of an account based on its initial balance
     * and associated transactions.
     *
     * @param accountId Unique account identifier
     * @return current account balance
     * @throws IllegalArgumentException if the account does not exist
     */
    public double getCurrentBalance(int accountId) {
        Account acc = accountDAO.getById(accountId);
        if (acc == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        double transactionSum = transactionDAO.getSumForAccount(accountId);
        return acc.getInitialBalance() + transactionSum;
    }
}
