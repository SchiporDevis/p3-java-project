package com.moneymanager.analysis;

import com.moneymanager.model.Transaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Analyzes spending and income by category.
 * Note: Works with categoryId. For category names, you need to join with Category data.
 */
public class CategorySummary {

    /**
     * Groups transactions by category ID.
     *
     * @param transactions list of transactions
     * @return map of category IDs to transaction lists
     */
    public static Map<Integer, List<Transaction>> groupByCategoryId(List<Transaction> transactions) {
        return transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getCategoryId));
    }

    /**
     * Calculates total spending by category ID.
     *
     * @param transactions list of transactions
     * @return map of category IDs to total amounts
     */
    public static Map<Integer, Double> getTotalByCategoryId(List<Transaction> transactions) {
        return transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCategoryId,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    /**
     * Calculates total spending by category ID for expenses only.
     *
     * @param transactions list of transactions
     * @return map of category IDs to total expense amounts
     */
    public static Map<Integer, Double> getExpensesByCategoryId(List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> Transaction.TransactionType.EXPENSE.equals(t.getType()))
                .collect(Collectors.groupingBy(
                        Transaction::getCategoryId,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    /**
     * Calculates total income by category ID.
     *
     * @param transactions list of transactions
     * @return map of category IDs to total income amounts
     */
    public static Map<Integer, Double> getIncomeByCategoryId(List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> Transaction.TransactionType.INCOME.equals(t.getType()))
                .collect(Collectors.groupingBy(
                        Transaction::getCategoryId,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    /**
     * Gets the top spending category IDs.
     *
     * @param transactions list of transactions
     * @param limit number of top categories to return
     * @return map of top category IDs with their total amounts
     */
    public static Map<Integer, Double> getTopCategories(List<Transaction> transactions, int limit) {
        return getExpensesByCategoryId(transactions).entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(limit)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    /**
     * Calculates percentage of spending in a category.
     *
     * @param transactions list of transactions
     * @param categoryId the category ID
     * @return percentage (0-100)
     */
    public static double getCategoryPercentage(List<Transaction> transactions, int categoryId) {
        double categoryTotal = getExpensesByCategoryId(transactions).getOrDefault(categoryId, 0.0);
        double totalExpenses = getExpensesByCategoryId(transactions).values().stream()
                .mapToDouble(Double::doubleValue)
                .sum();

        if (totalExpenses <= 0) {
            return 0;
        }

        return (categoryTotal / totalExpenses) * 100;
    }

    /**
     * Gets category summary for a date range.
     *
     * @param transactions list of transactions
     * @param startDate period start
     * @param endDate period end
     * @return map of category IDs to total amounts
     */
    public static Map<Integer, Double> getCategoryTotalForPeriod(List<Transaction> transactions,
                                                                   LocalDate startDate,
                                                                   LocalDate endDate) {
        return transactions.stream()
                .filter(t -> t.getDate().isAfter(startDate.minusDays(1)) && t.getDate().isBefore(endDate.plusDays(1)))
                .collect(Collectors.groupingBy(
                        Transaction::getCategoryId,
                        Collectors.summingDouble(Transaction::getAmount)
                ));
    }

    /**
     * Counts transactions by category ID.
     *
     * @param transactions list of transactions
     * @return map of category IDs to transaction counts
     */
    public static Map<Integer, Long> countByCategoryId(List<Transaction> transactions) {
        return transactions.stream()
                .collect(Collectors.groupingBy(Transaction::getCategoryId, Collectors.counting()));
    }

    /**
     * Calculates average transaction amount by category ID.
     *
     * @param transactions list of transactions
     * @return map of category IDs to average amounts
     */
    public static Map<Integer, Double> getAverageByCategoryId(List<Transaction> transactions) {
        return transactions.stream()
                .collect(Collectors.groupingBy(
                        Transaction::getCategoryId,
                        Collectors.averagingDouble(Transaction::getAmount)
                ));
    }

    /**
     * Generates a simple category summary report (by category ID).
     *
     * @param transactions list of transactions
     * @return formatted report string
     */
    public static String generateCategoryReport(List<Transaction> transactions) {
        Map<Integer, Double> expenses = getExpensesByCategoryId(transactions);

        if (expenses.isEmpty()) {
            return "No expense categories found";
        }

        StringBuilder report = new StringBuilder("Category Breakdown (by ID):\n");
        double totalExpenses = expenses.values().stream().mapToDouble(Double::doubleValue).sum();

        expenses.entrySet().stream()
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .forEach(entry -> {
                    double percentage = (entry.getValue() / totalExpenses) * 100;
                    report.append(String.format("Category ID %d: $%.2f (%.1f%%)\n",
                            entry.getKey(), entry.getValue(), percentage));
                });

        return report.toString();
    }
}

