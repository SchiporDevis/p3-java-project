package com.moneymanager.dao;

import com.moneymanager.model.Goal;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for {@link Goal}.
 * Provides database operations for financial goals.
 */
public class GoalDAO {

	/**
	 * Inserts a new goal into the database.
	 * @param g Goal object
	 */
    public void insert(Goal g) {
        String sql = "INSERT INTO goals(name, target_amount, current_amount, created_at, deadline) " +
                     "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, g.getName());
            stmt.setDouble(2, g.getTargetAmount());
            stmt.setDouble(3, g.getCurrentAmount());
            stmt.setString(4, g.getCreatedAt().toString());
            stmt.setString(5, g.getDeadline() != null ? g.getDeadline().toString() : null);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
	 * Returns a goal by its identifier.
	 * @param id Unique goal identifier
	 * @return the goal by its identifier
	 */
    public Goal getById(int id) {
        String sql = "SELECT * FROM goals WHERE id=?";
        Goal g = null;

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                g = mapRow(rs);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return g;
    }

    /**
	 * Returns a list with all goals.
	 * @return list of all goals
	 */
    public List<Goal> getAll() {
        List<Goal> list = new ArrayList<>();
        String sql = "SELECT * FROM goals";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    /**
	 * Updates an existing goal from the database.
	 * @param g Goal object
	 */
    public void update(Goal g) {
        String sql = "UPDATE goals SET name=?, target_amount=?, current_amount=?, created_at=?, deadline=? WHERE id=?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, g.getName());
            stmt.setDouble(2, g.getTargetAmount());
            stmt.setDouble(3, g.getCurrentAmount());
            stmt.setString(4, g.getCreatedAt().toString());
            stmt.setString(5, g.getDeadline() != null ? g.getDeadline().toString() : null);
            stmt.setInt(6, g.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Deletes a goal by ID.
     * @param id Goal identifier
     */
    public void delete(int id) {
        String sql = "DELETE FROM goals WHERE id=?";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            stmt.executeUpdate();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Maps a single result set row to a {@link Goal} object.
     *
     * @param rs result set positioned on a valid row
     * @return mapped {@link Goal} instance
     * @throws SQLException if a database access error occurs
     */

    private Goal mapRow(ResultSet rs) throws SQLException {
        Goal g = new Goal();
        g.setId(rs.getInt("id"));
        g.setName(rs.getString("name"));
        g.setTargetAmount(rs.getDouble("target_amount"));
        g.setCurrentAmount(rs.getDouble("current_amount"));
        g.setCreatedAt(LocalDate.parse(rs.getString("created_at")));

        String deadline = rs.getString("deadline");
        if (deadline != null) {
            g.setDeadline(LocalDate.parse(deadline));
        }

        return g;
    }
}