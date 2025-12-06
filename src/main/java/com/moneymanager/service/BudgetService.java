package com.moneymanager.service;

import com.moneymanager.dao.BudgetDAO;
import com.moneymanager.dao.CategoryDAO;
import com.moneymanager.dao.TransactionDAO;
import com.moneymanager.model.Budget;

import java.time.YearMonth;

public class BudgetService {

    private final BudgetDAO budgetDAO;
    private final TransactionDAO transactionDAO;
    private final CategoryDAO categoryDAO;

    public BudgetService(BudgetDAO budgetDAO, TransactionDAO transactionDAO, CategoryDAO categoryDAO) {
        this.budgetDAO = budgetDAO;
        this.transactionDAO = transactionDAO;
        this.categoryDAO = categoryDAO;
    }

    public void createBudget(int categoryId, double limitAmount, YearMonth period) {

        if (limitAmount <= 0)
            throw new IllegalArgumentException("Limit must be positive");

        if (!categoryDAO.exists(categoryId))
            throw new IllegalArgumentException("Category does not exist");

        if (!categoryDAO.isExpense(categoryId))
            throw new IllegalArgumentException("Budgets apply only to expense categories");

        if (budgetDAO.getForPeriod(categoryId, period) != null)
            throw new IllegalStateException("A budget already exists for this category and period");

        Budget b = new Budget();
        b.setCategoryId(categoryId);
        b.setLimitAmount(limitAmount);
        b.setPeriod(period);

        budgetDAO.insert(b);
    }

    public void updateBudget(Budget b) {

        if (b.getLimitAmount() <= 0)
            throw new IllegalArgumentException("Limit must be positive");

        if (budgetDAO.getById(b.getId()) == null)
            throw new IllegalArgumentException("Budget not found");

        budgetDAO.update(b);
    }

    public double computeCurrentAmount(int categoryId, YearMonth period) {
        String from = period.atDay(1).toString();
        String to = period.atEndOfMonth().toString();
        return transactionDAO.sumByCategoryAndDateRange(categoryId, from, to);
    }

    public double computeRemaining(int categoryId, YearMonth period) {
        Budget b = budgetDAO.getForPeriod(categoryId, period);
        if (b == null)
            return 0;

        return b.getLimitAmount() - computeCurrentAmount(categoryId, period);
    }
}
