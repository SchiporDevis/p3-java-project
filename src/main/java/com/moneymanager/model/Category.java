package com.moneymanager.model;

public class Category {
	
	public enum TransactionType {
		INCOME,
		EXPENSE
	}
	
	private int id;
	private String name;
	private TransactionType type;
	
	public Category() {}
	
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
	
	public TransactionType getType() {
		return type;
	}
	
	public void setType(TransactionType type) {
		this.type = type;
	}
}
