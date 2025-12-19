package com.moneymanager.dao;

import com.moneymanager.model.GoalContribution;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for {@link GoalContribution}.
 * Provides database operations for contributions made toward financial goals.
 */
public class GoalContributionDAO {

	/**
	 * Inserts a new goal contribution into the database.
	 * @param c GoalContribution object
	 */
    public void insert(GoalContribution c) {
        String sql = "INSERT INTO goal_contributions(goal_id, account_id, amount, date) VALUES(?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, c.getGoalId());
            stmt.setInt(2, c.getAccountId());
            stmt.setDouble(3, c.getAmount());
            stmt.setString(4, c.getDate().toString());

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Returns all contributions for a given goal.
     * @param goalId Unique goal identifier
     * @return list of all contributions towards a goal
     */
    public List<GoalContribution> getForGoal(int goalId) {
        List<GoalContribution> list = new ArrayList<>();
        String sql = "SELECT * FROM goal_contributions WHERE goal_id=?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, goalId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                GoalContribution c = new GoalContribution();
                c.setId(rs.getInt("id"));
                c.setGoalId(rs.getInt("goal_id"));
                c.setAccountId(rs.getInt("account_id"));
                c.setAmount(rs.getDouble("amount"));
                c.setDate(LocalDate.parse(rs.getString("date")));

                list.add(c);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}
