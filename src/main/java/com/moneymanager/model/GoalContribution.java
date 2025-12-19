package com.moneymanager.model;

import java.time.LocalDate;


/**
 * Represents a transaction (monetary contribution) made toward a financial goal.
 */
public class GoalContribution {
	private int id;
	private int goalId;
	private int accountId;
	private double amount;
	private LocalDate date;
	
	public GoalContribution() {}
	
    public int getId() { 
    	return id; 
    }
    
    public void setId(int id) {
    	this.id = id; 
    }

    public int getGoalId() { 
    	return goalId; 
    }
    
    public void setGoalId(int goalId) { 
    	this.goalId = goalId; 
    }

    public int getAccountId() { 
    	return accountId; 
    }
    
    public void setAccountId(int accountId) { 
    	this.accountId = accountId;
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
}
