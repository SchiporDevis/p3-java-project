package com.moneymanager.dao;

import com.moneymanager.model.Budget;

import java.sql.*;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for {@link Budget}.
 * Provides database operations for category budgets.
 */
public class BudgetDAO {

	/**
	 * Inserts a new budget into the database.
	 * @param b Budget object
	 */
    public void insert(Budget b) {
        String sql = "INSERT INTO budgets(category_id, limit_amount, period) VALUES(?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, b.getCategoryId());
            stmt.setDouble(2, b.getLimitAmount());
            stmt.setString(3, b.getPeriod().toString());  // YYYY-MM
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
	 * Updates an existing budget from the database.
	 * @param b Budget object
	 */
    public void update(Budget b) {
        String sql = "UPDATE budgets SET category_id=?, limit_amount=?, period=? WHERE id=?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, b.getCategoryId());
            stmt.setDouble(2, b.getLimitAmount());
            stmt.setString(3, b.getPeriod().toString());
            stmt.setInt(4, b.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /**
	 * Returns a budget from the database by its identifier.
	 * @param id Unique budget identifier
	 */
    public Budget getById(int id) {
        String sql = "SELECT * FROM budgets WHERE id=?";
        Budget b = null;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                b = new Budget();
                b.setId(rs.getInt("id"));
                b.setCategoryId(rs.getInt("category_id"));
                b.setLimitAmount(rs.getDouble("limit_amount"));
                b.setPeriod(YearMonth.parse(rs.getString("period")));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return b;
    }

    /**
     * Returns a budget for a given category and period.
     * @param categoryId Unique category identifier
     * @param period YearMonth object for the month
     * @return the budget or null if not found
     */
    public Budget getForPeriod(int categoryId, YearMonth period) {
        String sql = "SELECT * FROM budgets WHERE category_id=? AND period=?";
        Budget b = null;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, categoryId);
            stmt.setString(2, period.toString());

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                b = new Budget();
                b.setId(rs.getInt("id"));
                b.setCategoryId(rs.getInt("category_id"));
                b.setLimitAmount(rs.getDouble("limit_amount"));
                b.setPeriod(YearMonth.parse(rs.getString("period")));
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return b;
    }

    /**
     * Returns all budgets from the database.
     * @return List of all budgets
     */
    public List<Budget> getAll() {
        String sql = "SELECT * FROM budgets ORDER BY period DESC, category_id";
        List<Budget> budgets = new ArrayList<>();

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Budget b = new Budget();
                b.setId(rs.getInt("id"));
                b.setCategoryId(rs.getInt("category_id"));
                b.setLimitAmount(rs.getDouble("limit_amount"));
                b.setPeriod(YearMonth.parse(rs.getString("period")));
                budgets.add(b);
            }

        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        return budgets;
    }
    
    /**
     * Deletes a budget by ID.
     * @param id Budget identifier
     */
    public void delete(int id) {
        String sql = "DELETE FROM budgets WHERE id=?";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}