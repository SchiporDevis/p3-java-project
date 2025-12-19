package com.moneymanager.model;

import java.time.LocalDate;


/**
 * Represents a financial goal with a target amount and optional deadline.
 */
public class Goal {
	private int id;
	private String name;
	private double targetAmount;
	private double currentAmount;
	private LocalDate createdAt;
	private LocalDate deadline;
	
	public Goal() {}
	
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

    public double getTargetAmount() {
    	return targetAmount; 
    }
    
    public void setTargetAmount(double targetAmount) { 
    	this.targetAmount = targetAmount;
    }

    public double getCurrentAmount() {
    	return currentAmount; 
    }
    
    public void setCurrentAmount(double currentAmount) { 
    	this.currentAmount = currentAmount;
    }

    public LocalDate getCreatedAt() {
    	return createdAt;
    }
    
    public void setCreatedAt(LocalDate createdAt) { 
    	this.createdAt = createdAt;
    }

    public LocalDate getDeadline() { 
    	return deadline;
    }
    
    public void setDeadline(LocalDate deadline) { 
    	this.deadline = deadline; 
    }
}
