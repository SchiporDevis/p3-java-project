package com.moneymanager.service;

import com.moneymanager.dao.GoalDAO;
import com.moneymanager.dao.GoalContributionDAO;
import com.moneymanager.model.Goal;

import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for {@link Goal}.
 * Handles validation and business rules before database operations.
 */
public class GoalService {

    private final GoalDAO goalDAO;
    private final GoalContributionDAO contributionDAO;

    public GoalService(GoalDAO goalDAO, GoalContributionDAO contributionDAO) {
        this.goalDAO = goalDAO;
        this.contributionDAO = contributionDAO;
    }

    /**
     * Creates a new financial goal after validation.
     *
     * @param goal goal to be created
     * @throws IllegalArgumentException if validation fails
     */
    public void createGoal(Goal goal) {
        if (goal.getName() == null || goal.getName().isBlank()) {
            throw new IllegalArgumentException("Goal name cannot be empty.");
        }

        if (goal.getTargetAmount() <= 0) {
            throw new IllegalArgumentException("Target amount must be positive.");
        }

        if (goal.getCreatedAt() == null) {
            goal.setCreatedAt(LocalDate.now());
        }

        if (goal.getCurrentAmount() < 0) {
            goal.setCurrentAmount(0);
        }

        goalDAO.insert(goal);
    }

    /**
     * Updates an existing goal.
     *
     * @param goal goal to be updated
     * @throws IllegalArgumentException if validation fails
     */
    public void updateGoal(Goal goal) {
        if (goal.getId() <= 0) {
            throw new IllegalArgumentException("Invalid goal ID.");
        }

        if (goal.getTargetAmount() <= 0) {
            throw new IllegalArgumentException("Target amount must be positive.");
        }

        if (goalDAO.getById(goal.getId()) == null) {
            throw new IllegalArgumentException("Goal not found.");
        }

        goalDAO.update(goal);
    }

    /**
     * Returns a goal by its identifier.
     *
     * @param id goal identifier
     * @return the goal or null if not found
     */
    public Goal getById(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid goal ID.");
        }
        return goalDAO.getById(id);
    }

    /**
     * Returns all goals.
     *
     * @return list of all goals
     */
    public List<Goal> getAll() {
        return goalDAO.getAll();
    }

    /**
     * Computes the progress percentage of a goal.
     *
     * @param goalId goal identifier
     * @return progress as percentage (0-100)
     */
    public double getGoalProgress(int goalId) {
        Goal goal = goalDAO.getById(goalId);
        if (goal == null) {
            throw new IllegalArgumentException("Goal not found.");
        }
        return (goal.getCurrentAmount() / goal.getTargetAmount()) * 100;
    }

    /**
     * Deletes a goal by ID.
     *
     * @param id goal identifier
     * @throws IllegalArgumentException if goal not found
     */
    public void deleteGoal(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid goal ID.");
        }
        if (goalDAO.getById(id) == null) {
            throw new IllegalArgumentException("Goal not found.");
        }
        goalDAO.delete(id);
    }

    /**
     * Checks if a goal has been reached.
     *
     * @param goalId goal identifier
     * @return true if current amount >= target amount
     */
    public boolean isGoalReached(int goalId) {
        Goal goal = goalDAO.getById(goalId);
        if (goal == null) {
            throw new IllegalArgumentException("Goal not found.");
        }
        return goal.getCurrentAmount() >= goal.getTargetAmount();
    }

    /**
     * Checks if a goal is overdue (deadline passed).
     *
     * @param goalId goal identifier
     * @return true if deadline has passed
     */
    public boolean isGoalOverdue(int goalId) {
        Goal goal = goalDAO.getById(goalId);
        if (goal == null) {
            throw new IllegalArgumentException("Goal not found.");
        }
        if (goal.getDeadline() == null) {
            return false;
        }
        return LocalDate.now().isAfter(goal.getDeadline());
    }
}