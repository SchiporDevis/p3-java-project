package com.moneymanager.service;

import java.util.List;

import com.moneymanager.dao.*;
import com.moneymanager.model.Account;

public class AccountService {
	
	private final AccountDAO accountDAO;
	private final TransactionDAO transactionDAO;
	
	public AccountService(AccountDAO accountDAO, TransactionDAO transactionDAO) {
		this.accountDAO = accountDAO;
		this.transactionDAO = transactionDAO;
	}
	
	public void addAccount(Account account) {
        if (account.getName() == null || account.getName().isBlank()) {
            throw new IllegalArgumentException("Account name cannot be empty.");
        }
        accountDAO.insert(account);
    }
	
	public void updateAccount(Account account) {
        if (account.getId() <= 0) {
            throw new IllegalArgumentException("Invalid account ID.");
        }
        accountDAO.update(account);
    }
	
	public void deleteAccount(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid account ID.");
        }
        accountDAO.delete(id);
    }

    public Account getById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid account ID.");
        }
        return accountDAO.getById(id);
    }

    public List<Account> getAll() {
        return accountDAO.getAll();
    }

    public double getCurrentBalance(int accountId) {
        Account acc = accountDAO.getById(accountId);
        if (acc == null) {
            throw new IllegalArgumentException("Account not found.");
        }

        double transactionSum = transactionDAO.getSumForAccount(accountId);
        return acc.getInitialBalance() + transactionSum;
    }
}
