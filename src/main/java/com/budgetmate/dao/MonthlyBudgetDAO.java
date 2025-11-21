package com.budgetmate.dao;

import com.budgetmate.db.DatabaseConnection;
import java.sql.*;
import java.util.Properties;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Data Access Object for Monthly Budget entities
 */
public class MonthlyBudgetDAO {
    private DatabaseConnection dbConnection;

    public MonthlyBudgetDAO() {
        this.dbConnection = new DatabaseConnection();
    }

    /**
     * Get a database connection
     * 
     * @return the database connection
     * @throws SQLException if connection fails
     */
    private Connection getConnection() throws SQLException {
        Properties props = dbConnection.loadProperties();
        if (props == null) {
            throw new SQLException("Could not load database properties");
        }

        // Load the MySQL JDBC driver
        try {
            Class.forName(props.getProperty("db.driver"));
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }

        // Create and return the connection
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password"));
    }

    /**
     * Save or update a monthly budget for a user
     * 
     * @param userId    the user ID
     * @param amount    the budget amount
     * @param monthYear the month and year (YYYY-MM format)
     * @return true if successful, false otherwise
     */
    public boolean saveMonthlyBudget(int userId, double amount, String monthYear) {
        String sql = "INSERT INTO monthly_budgets (user_id, amount, month_year) VALUES (?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE amount = VALUES(amount), updated_at = CURRENT_TIMESTAMP";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setDouble(2, amount);
            pstmt.setString(3, monthYear);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Save monthly budget for current month
     * 
     * @param userId the user ID
     * @param amount the budget amount
     * @return true if successful, false otherwise
     */
    public boolean saveCurrentMonthBudget(int userId, double amount) {
        String currentMonthYear = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        return saveMonthlyBudget(userId, amount, currentMonthYear);
    }

    /**
     * Get monthly budget for a specific month
     * 
     * @param userId    the user ID
     * @param monthYear the month and year (YYYY-MM format)
     * @return the budget amount, or 0.0 if not found
     */
    public double getMonthlyBudget(int userId, String monthYear) {
        String sql = "SELECT amount FROM monthly_budgets WHERE user_id = ? AND month_year = ?";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, monthYear);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("amount");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    /**
     * Get current month's budget
     * 
     * @param userId the user ID
     * @return the current month's budget amount, or 0.0 if not found
     */
    public double getCurrentMonthBudget(int userId) {
        String currentMonthYear = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"));
        return getMonthlyBudget(userId, currentMonthYear);
    }

    /**
     * Check if user has a budget for current month
     * 
     * @param userId the user ID
     * @return true if budget exists, false otherwise
     */
    public boolean hasCurrentMonthBudget(int userId) {
        return getCurrentMonthBudget(userId) > 0;
    }

    /**
     * Delete a monthly budget
     * 
     * @param userId    the user ID
     * @param monthYear the month and year (YYYY-MM format)
     * @return true if successful, false otherwise
     */
    public boolean deleteMonthlyBudget(int userId, String monthYear) {
        String sql = "DELETE FROM monthly_budgets WHERE user_id = ? AND month_year = ?";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, monthYear);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get all budget goals for a user
     * 
     * @param userId the user ID
     * @return List of budget data as Object arrays [rowNumber, monthName,
     *         formattedAmount]
     */
    public java.util.List<Object[]> getAllBudgetGoals(int userId) {
        String sql = "SELECT month_year, amount FROM monthly_budgets WHERE user_id = ? ORDER BY month_year DESC";
        java.util.List<Object[]> budgetGoals = new java.util.ArrayList<>();

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            int rowNumber = 1;
            while (rs.next()) {
                String monthYear = rs.getString("month_year");
                double amount = rs.getDouble("amount");

                // Convert YYYY-MM format to month name
                String monthName = formatMonthYearToMonthName(monthYear);

                // Format amount with commas and MMK
                String formattedAmount = String.format("%,.0f MMK", amount);

                budgetGoals.add(new Object[] { rowNumber, monthName, formattedAmount });
                rowNumber++;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return budgetGoals;
    }

    /**
     * Convert YYYY-MM format to month name
     * 
     * @param monthYear the month and year in YYYY-MM format
     * @return the month name (e.g., "January 2024")
     */
    private String formatMonthYearToMonthName(String monthYear) {
        try {
            LocalDate date = LocalDate.parse(monthYear + "-01");
            return date.format(DateTimeFormatter.ofPattern("MMMM yyyy"));
        } catch (Exception e) {
            return monthYear; // Return original if parsing fails
        }
    }
}
