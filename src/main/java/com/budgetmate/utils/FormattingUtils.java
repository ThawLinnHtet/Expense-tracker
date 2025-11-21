package com.budgetmate.utils;

import java.text.DecimalFormat;

/**
 * Utility class for formatting currency, budget, and other numerical values
 */
public class FormattingUtils {

    /**
     * Formats a currency amount with MMK suffix
     * 
     * @param amount The amount to format
     * @return Formatted string like "1,500 MMK"
     */
    public static String formatCurrency(double amount) {
        DecimalFormat formatter = new DecimalFormat("#,##0");
        return formatter.format(amount) + " MMK";
    }

    /**
     * Formats a budget amount without currency suffix
     * 
     * @param amount The amount to format
     * @return Formatted string like "1,500"
     */
    public static String formatBudget(double amount) {
        DecimalFormat formatter = new DecimalFormat("#,##0");
        return formatter.format(amount);
    }

    /**
     * Formats a percentage value
     * 
     * @param value The percentage value (0.0 to 1.0)
     * @return Formatted string like "15.5%"
     */
    public static String formatPercentage(double value) {
        DecimalFormat formatter = new DecimalFormat("#0.0");
        return formatter.format(value * 100) + "%";
    }

    /**
     * Formats a decimal number with specified decimal places
     * 
     * @param value         The number to format
     * @param decimalPlaces Number of decimal places
     * @return Formatted string
     */
    public static String formatDecimal(double value, int decimalPlaces) {
        StringBuilder pattern = new StringBuilder("#,##0");
        if (decimalPlaces > 0) {
            pattern.append(".");
            for (int i = 0; i < decimalPlaces; i++) {
                pattern.append("0");
            }
        }
        DecimalFormat formatter = new DecimalFormat(pattern.toString());
        return formatter.format(value);
    }
}
