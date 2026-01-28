package com.moneymanager.ui;

import com.moneymanager.model.Budget;
import java.time.YearMonth;

/**
 * View model for displaying budget information in the table.
 * Combines budget data with calculated spending information.
 */
public class BudgetViewModel {
    private final Budget budget;
    private final String categoryName;
    private final double spent;
    private final double remaining;
    private final double progressPercent;
    private final String status;
    
    public BudgetViewModel(Budget budget, String categoryName, double spent) {
        this.budget = budget;
        this.categoryName = categoryName;
        this.spent = spent;
        this.remaining = budget.getLimitAmount() - spent;
        this.progressPercent = budget.getLimitAmount() > 0 ? (spent / budget.getLimitAmount()) * 100 : 0;
        
        if (spent > budget.getLimitAmount()) {
            this.status = "OVERSPENT";
        } else if (progressPercent >= 90) {
            this.status = "WARNING";
        } else if (progressPercent >= 75) {
            this.status = "CAUTION";
        } else {
            this.status = "OK";
        }
    }
    
    public Budget getBudget() { return budget; }
    public String getCategoryName() { return categoryName; }
    public YearMonth getPeriod() { return budget.getPeriod(); }
    public double getLimit() { return budget.getLimitAmount(); }
    public double getSpent() { return spent; }
    public double getRemaining() { return remaining; }
    public double getProgressPercent() { return progressPercent; }
    public String getStatus() { return status; }
    
    public boolean isOverspent() { return spent > budget.getLimitAmount(); }
    public boolean isWarning() { return progressPercent >= 90 && !isOverspent(); }
    public boolean isCaution() { return progressPercent >= 75 && !isWarning() && !isOverspent(); }
}
