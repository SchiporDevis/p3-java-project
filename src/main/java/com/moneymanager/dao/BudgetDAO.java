package com.moneymanager.dao;

import com.moneymanager.model.Budget;
import java.sql.*;
import java.time.YearMonth;

public class BudgetDAO {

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
}
