package com.moneymanager.model;
import java.time.YearMonth;
import com.moneymanager.dao.TransactionDAO;

/**
 * Represents a monthly budget assigned to a specific expense category.
 * The budget defines a spending limit for a given period.
 */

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
    
    /**
     * Computes the total amount spent in this budget period.
     */
    public double getCurrentAmount(TransactionDAO dao) {
        YearMonth p = getPeriod();
        String start = p.atDay(1).toString();
        String end = p.atEndOfMonth().toString();
        return dao.sumByCategoryAndDateRange(categoryId, start, end);
    }

}
