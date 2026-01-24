package com.moneymanager.service;

import com.moneymanager.dao.GoalContributionDAO;
import com.moneymanager.dao.GoalDAO;
import com.moneymanager.model.GoalContribution;
import com.moneymanager.model.Goal;

import java.time.LocalDate;
import java.util.List;

/**
 * Service layer for {@link GoalContribution}.
 * Handles validation and business rules before database operations.
 */
public class GoalContributionService {

    private final GoalContributionDAO contributionDAO;
    private final GoalDAO goalDAO;

    public GoalContributionService(GoalContributionDAO contributionDAO, GoalDAO goalDAO) {
        this.contributionDAO = contributionDAO;
        this.goalDAO = goalDAO;
    }

    /**
     * Records a contribution to a goal after validation.
     *
     * @param contribution contribution to be recorded
     * @throws IllegalArgumentException if validation fails
     */
    public void addContribution(GoalContribution contribution) {
        if (contribution.getGoalId() <= 0) {
            throw new IllegalArgumentException("Invalid goal ID.");
        }

        if (contribution.getAmount() <= 0) {
            throw new IllegalArgumentException("Contribution amount must be positive.");
        }

        Goal goal = goalDAO.getById(contribution.getGoalId());
        if (goal == null) {
            throw new IllegalArgumentException("Goal not found.");
        }

        // Prevent contributions beyond target amount
        if (goal.getCurrentAmount() + contribution.getAmount() > goal.getTargetAmount()) {
            throw new IllegalArgumentException(
                    "Contribution would exceed goal target amount of " + goal.getTargetAmount());
        }

        if (contribution.getDate() == null) {
            contribution.setDate(LocalDate.now());
        }

        contributionDAO.insert(contribution);

        // Update goal's current amount
        goal.setCurrentAmount(goal.getCurrentAmount() + contribution.getAmount());
        goalDAO.update(goal);
    }

    /**
     * Returns all contributions for a specific goal.
     *
     * @param goalId goal identifier
     * @return list of contributions for the goal
     */
    public List<GoalContribution> getContributionsByGoal(int goalId) {
        if (goalId <= 0) {
            throw new IllegalArgumentException("Invalid goal ID.");
        }
        return contributionDAO.getForGoal(goalId);
    }

    /**
     * Returns the total contribution amount for a goal.
     *
     * @param goalId goal identifier
     * @return total contributed amount
     */
    public double getTotalContribution(int goalId) {
        return getContributionsByGoal(goalId).stream()
                .mapToDouble(GoalContribution::getAmount)
                .sum();
    }
}
