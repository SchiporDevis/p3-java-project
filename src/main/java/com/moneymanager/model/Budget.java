package com.moneymanager.model;

import java.time.YearMonth;

public class Budget {
	private int id;
	private int categoryId;
	private double limitAmount;
	private YearMonth period;
	
	public Budget() {}
	
    public int getId() { 
    	return id;
    }
    
    public void setId(int id) {
    	this.id = id; 
    }

    public int getCategoryId() { 
    	return categoryId; 
    }
    
    public void setCategoryId(int categoryId) { 
    	this.categoryId = categoryId;
    }

    public double getLimitAmount() {
    	return limitAmount; 
    }
    
    public void setLimitAmount(double limitAmount) { 
    	this.limitAmount = limitAmount;
    }

    public YearMonth getPeriod() {
    	return period; 
    }
    
    public void setPeriod(YearMonth period) { 
    	this.period = period; 
    }
}
