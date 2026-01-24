package com.moneymanager.util;

/**
 * Utility class for input validation
 */
public class ValidationUtils {

    /**
     * Validates if a string is not null and not empty/blank.
     *
     * @param value the string to validate
     * @return true if valid
     */
    public static boolean isValidString(String value) {
        return value != null && !value.isBlank();
    }

    /**
     * Validates if a number is positive.
     *
     * @param value the number to validate
     * @return true if positive
     */
    public static boolean isPositive(double value) {
        return value > 0;
    }

    /**
     * Validates if a number is non-negative.
     *
     * @param value the number to validate
     * @return true if non-negative
     */
    public static boolean isNonNegative(double value) {
        return value >= 0;
    }

    /**
     * Validates if a number is within a range.
     *
     * @param value the number to validate
     * @param min minimum value (inclusive)
     * @param max maximum value (inclusive)
     * @return true if within range
     */
    public static boolean isInRange(double value, double min, double max) {
        return value >= min && value <= max;
    }

    /**
     * Validates if an email address has a valid format.
     *
     * @param email the email to validate
     * @return true if valid email format
     */
    public static boolean isValidEmail(String email) {
        if (!isValidString(email)) {
            return false;
        }
        String emailPattern = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailPattern);
    }

    /**
     * Validates if a string has a minimum length.
     *
     * @param value the string to validate
     * @param minLength minimum length required
     * @return true if valid
     */
    public static boolean hasMinLength(String value, int minLength) {
        return isValidString(value) && value.length() >= minLength;
    }

    /**
     * Validates if a string has a maximum length.
     *
     * @param value the string to validate
     * @param maxLength maximum length allowed
     * @return true if valid
     */
    public static boolean hasMaxLength(String value, int maxLength) {
        return value == null || value.length() <= maxLength;
    }

    /**
     * Validates if a string length is within range.
     *
     * @param value the string to validate
     * @param minLength minimum length
     * @param maxLength maximum length
     * @return true if valid
     */
    public static boolean hasValidLength(String value, int minLength, int maxLength) {
        return isValidString(value) && value.length() >= minLength && value.length() <= maxLength;
    }

    /**
     * Validates if an ID is valid (positive integer).
     *
     * @param id the ID to validate
     * @return true if valid
     */
    public static boolean isValidId(int id) {
        return id > 0;
    }

    /**
     * Validates if a string contains only digits.
     *
     * @param value the string to validate
     * @return true if only digits
     */
    public static boolean isNumeric(String value) {
        return isValidString(value) && value.matches("\\d+");
    }

    /**
     * Validates if a string contains only letters.
     *
     * @param value the string to validate
     * @return true if only letters
     */
    public static boolean isAlphabetic(String value) {
        return isValidString(value) && value.matches("[a-zA-Z]+");
    }

    /**
     * Validates if a string contains only alphanumeric characters.
     *
     * @param value the string to validate
     * @return true if alphanumeric
     */
    public static boolean isAlphanumeric(String value) {
        return isValidString(value) && value.matches("[a-zA-Z0-9]+");
    }
}

