package com.moneymanager.service;

import com.moneymanager.dao.CategoryDAO;
import com.moneymanager.model.Category;

import java.util.List;

/**
 * Service layer for {@link Category}.
 * Handles validation and business rules before database operations.
 */
public class CategoryService {

    private final CategoryDAO categoryDAO;

    public CategoryService(CategoryDAO categoryDAO) {
        this.categoryDAO = categoryDAO;
    }

    /**
     * Creates a new category after validation.
     *
     * @param category category to be created
     * @throws IllegalArgumentException if validation fails
     */
    public void createCategory(Category category) {
        if (category.getName() == null || category.getName().isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }

        if (category.getType() == null) {
            throw new IllegalArgumentException("Category type must be specified (INCOME or EXPENSE).");
        }

        categoryDAO.insert(category);
    }

    /**
     * Updates an existing category.
     *
     * @param category category to be updated
     * @throws IllegalArgumentException if validation fails
     */
    public void updateCategory(Category category) {
        if (category.getId() <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        if (category.getName() == null || category.getName().isBlank()) {
            throw new IllegalArgumentException("Category name cannot be empty.");
        }

        if (!categoryDAO.exists(category.getId())) {
            throw new IllegalArgumentException("Category not found.");
        }

        categoryDAO.update(category);
    }

    /**
     * Deletes a category by its identifier.
     *
     * @param id category identifier
     * @throws IllegalArgumentException if the identifier is invalid
     */
    public void deleteCategory(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }

        if (!categoryDAO.exists(id)) {
            throw new IllegalArgumentException("Category not found.");
        }

        categoryDAO.delete(id);
    }

    /**
     * Returns a category by its identifier.
     *
     * @param id category identifier
     * @return the category or null if not found
     */
    public Category getById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid category ID.");
        }
        return categoryDAO.getById(id);
    }

    /**
     * Returns all categories.
     *
     * @return list of all categories
     */
    public List<Category> getAll() {
        return categoryDAO.getAll();
    }

    /**
     * Returns all income categories.
     *
     * @return list of income categories
     */
    public List<Category> getIncomeCategories() {
        return categoryDAO.getAll().stream()
                .filter(c -> c.getType() == Category.TransactionType.INCOME)
                .toList();
    }

    /**
     * Returns all expense categories.
     *
     * @return list of expense categories
     */
    public List<Category> getExpenseCategories() {
        return categoryDAO.getAll().stream()
                .filter(c -> c.getType() == Category.TransactionType.EXPENSE)
                .toList();
    }
}
