package com.moneymanager.model;

/**
 * Represents a financial account used to store money.
 * An account has an initial balance and is associated with transactions.
 */
public class Account {
	private int id;
	private String name;
	private double initialBalance;
	
	public Account() {}
	
	public int getId() {
		return id;
	}
	
	public void setId(int id) {
		this.id = id;
	}
	
	public String getName() {
		return name;
	}
	
	public void setName(String name) {
		this.name = name;
	}
	
	public double getInitialBalance() {
		return initialBalance;
	}
	
	public void setInitialBalance(double initialBalance) {
		this.initialBalance = initialBalance;
	}
}
