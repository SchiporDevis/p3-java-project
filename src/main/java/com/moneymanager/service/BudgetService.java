package com.moneymanager.service;

import com.moneymanager.dao.BudgetDAO;
import com.moneymanager.dao.CategoryDAO;
import com.moneymanager.dao.TransactionDAO;
import com.moneymanager.model.Budget;

import java.time.YearMonth;
import java.util.List;

/**
 * Service layer for {@link Budget}.
 * Handles validation and business rules before database operations.
 */
public class BudgetService {

    private final BudgetDAO budgetDAO;
    private final TransactionDAO transactionDAO;
    private final CategoryDAO categoryDAO;

    public BudgetService(BudgetDAO budgetDAO, TransactionDAO transactionDAO, CategoryDAO categoryDAO) {
        this.budgetDAO = budgetDAO;
        this.transactionDAO = transactionDAO;
        this.categoryDAO = categoryDAO;
    }

    /**
     * Creates a new monthly budget for a specific category.
     *
     * @param categoryId Unique category identifier
     * @param limitAmount budget spending limit
     * @param period budget month and year
     * @throws IllegalArgumentException if validation fails
     * @throws IllegalStateException if a budget already exists for the given period
     */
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

    /**
     * Updates an existing budget.
     *
     * @param b budget to be updated
     * @throws IllegalArgumentException if the budget is invalid or not found
     */
    public void updateBudget(Budget b) {

        if (b.getLimitAmount() <= 0)
            throw new IllegalArgumentException("Limit must be positive");

        if (budgetDAO.getById(b.getId()) == null)
            throw new IllegalArgumentException("Budget not found");

        budgetDAO.update(b);
    }

    /**
     * Computes the total amount spent for a given category and period.
     *
     * @param categoryId category identifier
     * @param period budget period
     * @return total spent amount
     */
    public double computeCurrentAmount(int categoryId, YearMonth period) {
        String from = period.atDay(1).toString();
        String to = period.atEndOfMonth().toString();
        return transactionDAO.sumByCategoryAndDateRange(categoryId, from, to);
    }

    /**
     * Computes the remaining available budget for a given category and period.
     *
     * @param categoryId category identifier
     * @param period budget period
     * @return remaining budget amount, or 0 if no budget exists
     */
    public double computeRemaining(int categoryId, YearMonth period) {
        Budget b = budgetDAO.getForPeriod(categoryId, period);
        if (b == null)
            return 0;

        return b.getLimitAmount() - computeCurrentAmount(categoryId, period);
    }

    /**
     * Gets all budgets.
     *
     * @return list of all budgets
     */
    public List<Budget> getAll() {
        return budgetDAO.getAll();
    }
    
    /**
     * Deletes a budget by ID.
     *
     * @param id budget identifier
     * @throws IllegalArgumentException if budget not found
     */
    public void deleteBudget(int id) {
        if (budgetDAO.getById(id) == null)
            throw new IllegalArgumentException("Budget not found");
        budgetDAO.delete(id);
    }

    /**
     * Fetches the existing budget for a category and period.
     *
     * @param categoryId category identifier
     * @param period budget period
     * @return the existing budget, or null if no budget exists for the given category and period
     */
    public Budget getForPeriod(int categoryId, YearMonth period) {
        return budgetDAO.getForPeriod(categoryId, period);
    }
}