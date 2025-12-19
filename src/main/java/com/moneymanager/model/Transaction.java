package com.moneymanager.model;

import java.time.LocalDate;

/**
 * Represents a financial transaction.
 * A transaction can be an income, an expense, or part of a transfer between accounts.
 */
public class Transaction {
	
	/**
     * Defines the transaction type.
     */
	public enum TransactionType {
		INCOME,
		EXPENSE
	}
	
	private int id;
	private int accountId;
	private int categoryId;
	private double amount;
	private LocalDate date;
	private String description;
	private TransactionType type;
	private boolean isTransfer;
	private Integer transferPairId;
	
	public Transaction() {}
	
	public int getId() {
		return id;
	}
	
	public void setId(int id) {
		this.id = id;
	}
	
	public int getAccountId() { 
		return accountId;
	}
	
    public void setAccountId(int accountId) { 
    	this.accountId = accountId;
    }

    public int getCategoryId() {
    	return categoryId;
    }
    
    public void setCategoryId(int categoryId) {
    	this.categoryId = categoryId;
    }

    public double getAmount() {
    	return amount;
    }
    
    public void setAmount(double amount) {
    	this.amount = amount;
    }

    public LocalDate getDate() {
    	return date;
    }
    
    public void setDate(LocalDate date) {
    	this.date = date;
    }

    public String getDescription() {
    	return description;
    }
    
    public void setDescription(String description) {
    	this.description = description; 
    }
    
    public TransactionType getType() {
    	return type;
    }
    
    public void setType(TransactionType type) {
    	this.type = type;
    }
    
    public boolean isTransfer() {
    	return isTransfer;
    }
    
    public void setTransfer(boolean transfer) {
    	isTransfer = transfer;
    } 
    
    public Integer getTransferPairId() {
    	return transferPairId;
    }
    
    public void setTransferPairId(Integer transferPairId) {
    	this.transferPairId = transferPairId;
    }
}
