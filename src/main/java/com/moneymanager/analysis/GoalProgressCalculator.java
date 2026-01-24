package com.moneymanager.analysis;

import com.moneymanager.model.Goal;
import com.moneymanager.model.GoalContribution;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Calculates and analyzes goal progress.
 */
public class GoalProgressCalculator {

    /**
     * Calculates progress percentage for a goal.
     *
     * @param goal the goal
     * @return progress as percentage (0-100+)
     */
    public static double calculateProgressPercentage(Goal goal) {
        if (goal.getTargetAmount() <= 0) {
            return 0;
        }
        return (goal.getCurrentAmount() / goal.getTargetAmount()) * 100;
    }

    /**
     * Calculates remaining amount to reach goal.
     *
     * @param goal the goal
     * @return remaining amount
     */
    public static double calculateRemainingAmount(Goal goal) {
        return Math.max(0, goal.getTargetAmount() - goal.getCurrentAmount());
    }

    /**
     * Calculates number of days remaining until goal deadline.
     *
     * @param goal the goal
     * @return days remaining (negative if deadline passed)
     */
    public static long calculateDaysRemaining(Goal goal) {
        if (goal.getDeadline() == null) {
            return -1;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), goal.getDeadline());
    }

    /**
     * Calculates required daily contribution to meet goal by deadline.
     *
     * @param goal the goal
     * @return daily contribution needed
     */
    public static double calculateDailyContributionNeeded(Goal goal) {
        if (goal.getDeadline() == null) {
            return 0;
        }

        double remaining = calculateRemainingAmount(goal);
        long daysRemaining = calculateDaysRemaining(goal);

        if (daysRemaining <= 0) {
            return 0;
        }

        return remaining / daysRemaining;
    }

    /**
     * Calculates required monthly contribution to meet goal by deadline.
     *
     * @param goal the goal
     * @return monthly contribution needed
     */
    public static double calculateMonthlyContributionNeeded(Goal goal) {
        return calculateDailyContributionNeeded(goal) * 30;
    }

    /**
     * Determines if goal is on track to be reached by deadline.
     *
     * @param goal the goal
     * @param currentContributionRate average monthly contribution rate
     * @return true if on track
     */
    public static boolean isOnTrack(Goal goal, double currentContributionRate) {
        if (goal.getDeadline() == null) {
            return false;
        }

        double monthsRemaining = calculateDaysRemaining(goal) / 30.0;
        double projectedAmount = goal.getCurrentAmount() + (currentContributionRate * monthsRemaining);

        return projectedAmount >= goal.getTargetAmount();
    }

    /**
     * Analyzes the pace of contributions.
     *
     * @param goal the goal
     * @param contributions list of contributions
     * @return formatted analysis string
     */
    public static String analyzeContributionPace(Goal goal, List<GoalContribution> contributions) {
        if (contributions.isEmpty()) {
            return "No contributions yet";
        }

        double avgContribution = contributions.stream()
                .mapToDouble(GoalContribution::getAmount)
                .average()
                .orElse(0);

        double progressPercent = calculateProgressPercentage(goal);
        double remaining = calculateRemainingAmount(goal);
        long daysRemaining = calculateDaysRemaining(goal);

        if (daysRemaining <= 0) {
            return String.format("Goal deadline has passed. Current progress: %.1f%%", progressPercent);
        }

        double dailyNeeded = calculateDailyContributionNeeded(goal);
        double avgDaily = avgContribution / 30;

        String pace = avgDaily >= dailyNeeded ? "AHEAD of schedule" : "BEHIND schedule";

        return String.format(
                "Progress: %.1f%% | Remaining: $%.2f | Days Left: %d\n" +
                "Avg Contribution: $%.2f | Status: %s",
                progressPercent, remaining, daysRemaining, avgContribution, pace
        );
    }

    /**
     * Checks if goal is achievable.
     *
     * @param goal the goal
     * @param contributionRate current monthly contribution rate
     * @return true if achievable before deadline
     */
    public static boolean isAchievable(Goal goal, double contributionRate) {
        if (goal.getDeadline() == null) {
            return true;
        }

        if (calculateDaysRemaining(goal) <= 0) {
            return goal.getCurrentAmount() >= goal.getTargetAmount();
        }

        return isOnTrack(goal, contributionRate);
    }
}

