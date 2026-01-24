package com.moneymanager.util;

import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utility class for formatting values (currency, dates, etc.)
 */
public class FormatUtils {

    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.US);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /**
     * Formats a double value as currency.
     *
     * @param amount the amount to format
     * @return formatted currency string (e.g., "$1,234.56")
     */
    public static String formatCurrency(double amount) {
        return CURRENCY_FORMAT.format(amount);
    }

    /**
     * Formats a double value as currency with custom precision.
     *
     * @param amount the amount to format
     * @param decimalPlaces number of decimal places
     * @return formatted currency string
     */
    public static String formatCurrency(double amount, int decimalPlaces) {
        String format = String.format("%%.%df", decimalPlaces);
        return String.format("$" + format, amount);
    }

    /**
     * Formats a LocalDate as a date string.
     *
     * @param date the date to format
     * @return formatted date string (e.g., "25/01/2026")
     */
    public static String formatDate(LocalDate date) {
        if (date == null) {
            return "N/A";
        }
        return date.format(DATE_FORMATTER);
    }

    /**
     * Formats a LocalDate with a custom pattern.
     *
     * @param date the date to format
     * @param pattern the date pattern
     * @return formatted date string
     */
    public static String formatDate(LocalDate date, String pattern) {
        if (date == null) {
            return "N/A";
        }
        return date.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * Formats a percentage value.
     *
     * @param value the percentage value (0-100)
     * @return formatted percentage string (e.g., "75.50%")
     */
    public static String formatPercentage(double value) {
        return String.format("%.2f%%", value);
    }

    /**
     * Formats a percentage value with custom decimal places.
     *
     * @param value the percentage value
     * @param decimalPlaces number of decimal places
     * @return formatted percentage string
     */
    public static String formatPercentage(double value, int decimalPlaces) {
        String format = String.format("%%.%df%%%%", decimalPlaces);
        return String.format(format, value);
    }

    /**
     * Truncates a string to a maximum length with ellipsis.
     *
     * @param text the text to truncate
     * @param maxLength maximum length
     * @return truncated string
     */
    public static String truncate(String text, int maxLength) {
        if (text == null || text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength - 3) + "...";
    }

    /**
     * Formats a number with thousand separators.
     *
     * @param number the number to format
     * @return formatted number string
     */
    public static String formatNumber(long number) {
        return String.format("%,d", number);
    }

    /**
     * Formats a decimal number with thousand separators and specified decimal places.
     *
     * @param number the number to format
     * @param decimalPlaces number of decimal places
     * @return formatted number string
     */
    public static String formatNumber(double number, int decimalPlaces) {
        String format = String.format("%%.%df", decimalPlaces);
        return String.format("%,"+format, number);
    }
}

