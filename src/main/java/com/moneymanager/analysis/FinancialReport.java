package com.moneymanager.analysis;

import com.moneymanager.model.Transaction;
import com.moneymanager.model.Budget;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Generates comprehensive financial reports.
 */
public class FinancialReport {

    /**
     * Calculates total income for a given period.
     *
     * @param transactions list of transactions
     * @param startDate period start date
     * @param endDate period end date
     * @return total income
     */
    public static double calculateTotalIncome(List<Transaction> transactions, LocalDate startDate, LocalDate endDate) {
        return transactions.stream()
                .filter(t -> t.getDate().isAfter(startDate.minusDays(1)) && t.getDate().isBefore(endDate.plusDays(1)))
                .filter(t -> Transaction.TransactionType.INCOME.equals(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Calculates total expenses for a given period.
     *
     * @param transactions list of transactions
     * @param startDate period start date
     * @param endDate period end date
     * @return total expenses
     */
    public static double calculateTotalExpenses(List<Transaction> transactions, LocalDate startDate, LocalDate endDate) {
        return transactions.stream()
                .filter(t -> t.getDate().isAfter(startDate.minusDays(1)) && t.getDate().isBefore(endDate.plusDays(1)))
                .filter(t -> Transaction.TransactionType.EXPENSE.equals(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Calculates net income (income - expenses) for a period.
     *
     * @param transactions list of transactions
     * @param startDate period start date
     * @param endDate period end date
     * @return net income
     */
    public static double calculateNetIncome(List<Transaction> transactions, LocalDate startDate, LocalDate endDate) {
        return calculateTotalIncome(transactions, startDate, endDate) -
               calculateTotalExpenses(transactions, startDate, endDate);
    }

    /**
     * Calculates the average transaction amount.
     *
     * @param transactions list of transactions
     * @return average amount
     */
    public static double calculateAverageTransaction(List<Transaction> transactions) {
        if (transactions.isEmpty()) {
            return 0;
        }
        return transactions.stream()
                .mapToDouble(Transaction::getAmount)
                .average()
                .orElse(0);
    }

    /**
     * Finds the largest transaction amount.
     *
     * @param transactions list of transactions
     * @return largest amount
     */
    public static double getMaxTransaction(List<Transaction> transactions) {
        return transactions.stream()
                .mapToDouble(Transaction::getAmount)
                .max()
                .orElse(0);
    }

    /**
     * Finds the smallest transaction amount.
     *
     * @param transactions list of transactions
     * @return smallest amount
     */
    public static double getMinTransaction(List<Transaction> transactions) {
        return transactions.stream()
                .mapToDouble(Transaction::getAmount)
                .min()
                .orElse(0);
    }

    /**
     * Compares budget against actual spending.
     *
     * @param budget the budget
     * @param actualSpending actual spending amount
     * @return variance (positive = under budget, negative = over budget)
     */
    public static double calculateBudgetVariance(Budget budget, double actualSpending) {
        return budget.getLimitAmount() - actualSpending;
    }

    /**
     * Calculates budget utilization percentage.
     *
     * @param budget the budget
     * @param actualSpending actual spending
     * @return percentage used (0-100+)
     */
    public static double calculateBudgetUtilization(Budget budget, double actualSpending) {
        if (budget.getLimitAmount() <= 0) {
            return 0;
        }
        return (actualSpending / budget.getLimitAmount()) * 100;
    }

    /**
     * Checks if budget has been exceeded.
     *
     * @param budget the budget
     * @param actualSpending actual spending
     * @return true if over budget
     */
    public static boolean isBudgetExceeded(Budget budget, double actualSpending) {
        return actualSpending > budget.getLimitAmount();
    }

    /**
     * Groups transactions by date and counts them per day.
     *
     * @param transactions list of transactions
     * @return map of dates to transaction counts
     */
    public static Map<LocalDate, Long> groupTransactionsByDate(List<Transaction> transactions) {
        return transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getDate, Collectors.counting()));
    }

    /**
     * Generates a summary report.
     *
     * @param transactions list of transactions
     * @param startDate period start
     * @param endDate period end
     * @return formatted report string
     */
    public static String generateSummaryReport(List<Transaction> transactions, LocalDate startDate, LocalDate endDate) {
        double income = calculateTotalIncome(transactions, startDate, endDate);
        double expenses = calculateTotalExpenses(transactions, startDate, endDate);
        double net = income - expenses;

        return String.format(
                "Financial Report: %s to %s\n" +
                "Total Income: $%.2f\n" +
                "Total Expenses: $%.2f\n" +
                "Net: $%.2f\n" +
                "Transactions: %d",
                startDate, endDate, income, expenses, net, transactions.size()
        );
    }
}

