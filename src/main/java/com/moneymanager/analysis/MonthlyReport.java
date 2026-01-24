package com.moneymanager.analysis;

import com.moneymanager.model.Transaction;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Generates monthly financial reports and analysis.
 */
public class MonthlyReport {

    /**
     * Gets all transactions for a specific month.
     *
     * @param transactions list of all transactions
     * @param yearMonth the year and month to filter
     * @return filtered list of transactions
     */
    public static List<Transaction> getMonthlyTransactions(List<Transaction> transactions, YearMonth yearMonth) {
        return transactions.stream()
                .filter(t -> YearMonth.from(t.getDate()).equals(yearMonth))
                .collect(Collectors.toList());
    }

    /**
     * Calculates total monthly income.
     *
     * @param transactions list of transactions
     * @param yearMonth the year and month
     * @return total income
     */
    public static double getMonthlyIncome(List<Transaction> transactions, YearMonth yearMonth) {
        return getMonthlyTransactions(transactions, yearMonth).stream()
                .filter(t -> Transaction.TransactionType.INCOME.equals(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Calculates total monthly expenses.
     *
     * @param transactions list of transactions
     * @param yearMonth the year and month
     * @return total expenses
     */
    public static double getMonthlyExpenses(List<Transaction> transactions, YearMonth yearMonth) {
        return getMonthlyTransactions(transactions, yearMonth).stream()
                .filter(t -> Transaction.TransactionType.EXPENSE.equals(t.getType()))
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Calculates net monthly income (income - expenses).
     *
     * @param transactions list of transactions
     * @param yearMonth the year and month
     * @return net income
     */
    public static double getMonthlyNetIncome(List<Transaction> transactions, YearMonth yearMonth) {
        return getMonthlyIncome(transactions, yearMonth) - getMonthlyExpenses(transactions, yearMonth);
    }

    /**
     * Groups monthly transactions by day.
     *
     * @param transactions list of transactions
     * @param yearMonth the year and month
     * @return map of days to transaction lists
     */
    public static Map<Integer, List<Transaction>> groupByDay(List<Transaction> transactions, YearMonth yearMonth) {
        return getMonthlyTransactions(transactions, yearMonth).stream()
                .collect(Collectors.groupingBy(t -> t.getDate().getDayOfMonth()));
    }

    /**
     * Compares current month with previous month.
     *
     * @param transactions list of transactions
     * @param currentMonth current month to analyze
     * @return formatted comparison string
     */
    public static String compareWithPreviousMonth(List<Transaction> transactions, YearMonth currentMonth) {
        YearMonth previousMonth = currentMonth.minusMonths(1);

        double currentIncome = getMonthlyIncome(transactions, currentMonth);
        double previousIncome = getMonthlyIncome(transactions, previousMonth);
        double currentExpenses = getMonthlyExpenses(transactions, currentMonth);
        double previousExpenses = getMonthlyExpenses(transactions, previousMonth);

        double incomeChange = ((currentIncome - previousIncome) / Math.max(previousIncome, 1)) * 100;
        double expenseChange = ((currentExpenses - previousExpenses) / Math.max(previousExpenses, 1)) * 100;

        return String.format(
                "Previous Month: Income $%.2f | Expenses $%.2f\n" +
                "Current Month: Income $%.2f | Expenses $%.2f\n" +
                "Income Change: %+.1f%% | Expense Change: %+.1f%%",
                previousIncome, previousExpenses, currentIncome, currentExpenses,
                incomeChange, expenseChange
        );
    }

    /**
     * Calculates average daily spending for the month.
     *
     * @param transactions list of transactions
     * @param yearMonth the year and month
     * @return average daily spending
     */
    public static double getAverageDailySpending(List<Transaction> transactions, YearMonth yearMonth) {
        double monthlyExpenses = getMonthlyExpenses(transactions, yearMonth);
        int daysInMonth = yearMonth.atEndOfMonth().getDayOfMonth();
        return monthlyExpenses / daysInMonth;
    }

    /**
     * Generates a monthly report summary.
     *
     * @param transactions list of transactions
     * @param yearMonth the year and month
     * @return formatted report string
     */
    public static String generateMonthlyReport(List<Transaction> transactions, YearMonth yearMonth) {
        double income = getMonthlyIncome(transactions, yearMonth);
        double expenses = getMonthlyExpenses(transactions, yearMonth);
        double net = income - expenses;
        double avgDaily = getAverageDailySpending(transactions, yearMonth);
        int transactionCount = getMonthlyTransactions(transactions, yearMonth).size();

        return String.format(
                "Monthly Report: %s\n" +
                "Income: $%.2f\n" +
                "Expenses: $%.2f\n" +
                "Net: $%.2f\n" +
                "Avg Daily Spending: $%.2f\n" +
                "Transaction Count: %d",
                yearMonth, income, expenses, net, avgDaily, transactionCount
        );
    }
}

