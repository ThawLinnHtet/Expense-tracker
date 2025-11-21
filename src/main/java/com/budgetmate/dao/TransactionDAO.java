package com.budgetmate.dao;

import com.budgetmate.models.Transaction;
import com.budgetmate.models.Expense;
import com.budgetmate.models.Income;
import com.budgetmate.db.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Properties;

/**
 * Data Access Object for Transaction entities
 */
public class TransactionDAO {
    private DatabaseConnection dbConnection;

    public TransactionDAO() {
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
     * Save a new expense to the database
     * 
     * @param expense the expense to save
     * @param userId  the user ID
     * @return the generated expense ID if successful, -1 otherwise
     */
    public int saveExpense(Expense expense, int userId) {
        String sql = "INSERT INTO transactions (user_id, category_id, amount, type, description, date) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, getCategoryId(expense.getCategory(), "expense"));
            pstmt.setDouble(3, expense.getAmount());
            pstmt.setString(4, "expense");
            pstmt.setString(5, expense.getDescription());
            // Use timestamp to store full date and time information
            pstmt.setTimestamp(6, new java.sql.Timestamp(expense.getDate().getTime()));

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Save a new income to the database
     * 
     * @param income the income to save
     * @param userId the user ID
     * @return the generated income ID if successful, -1 otherwise
     */
    public int saveIncome(Income income, int userId) {
        String sql = "INSERT INTO transactions (user_id, category_id, amount, type, description, date) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, getCategoryId(income.getCategory(), "income"));
            pstmt.setDouble(3, income.getAmount());
            pstmt.setString(4, "income");
            pstmt.setString(5, income.getDescription());
            // Use timestamp to store full date and time information
            pstmt.setTimestamp(6, new java.sql.Timestamp(income.getDate().getTime()));

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /**
     * Get all expenses for a user
     * 
     * @param userId the user ID
     * @return list of expenses
     */
    public List<Expense> getExpensesByUserId(int userId) {
        List<Expense> expenses = new ArrayList<>();
        String sql = "SELECT t.transaction_id, t.amount, t.description, t.date, c.name as category " +
                "FROM transactions t " +
                "JOIN categories c ON t.category_id = c.category_id " +
                "WHERE t.user_id = ? AND t.type = 'expense' " +
                "ORDER BY t.date DESC, t.transaction_id DESC";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Expense expense = new Expense(
                        rs.getInt("transaction_id"),
                        rs.getString("category"),
                        rs.getDouble("amount"),
                        rs.getTimestamp("date"), // Use timestamp instead of date
                        com.budgetmate.models.ExpenseType.EXPENSE,
                        userId,
                        rs.getString("description")); // Add description from database
                expenses.add(expense);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return expenses;
    }

    /**
     * Get all incomes for a user
     * 
     * @param userId the user ID
     * @return list of incomes
     */
    public List<Income> getIncomesByUserId(int userId) {
        List<Income> incomes = new ArrayList<>();
        String sql = "SELECT t.transaction_id, t.amount, t.description, t.date, c.name as category " +
                "FROM transactions t " +
                "JOIN categories c ON t.category_id = c.category_id " +
                "WHERE t.user_id = ? AND t.type = 'income' " +
                "ORDER BY t.date DESC, t.transaction_id DESC";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Income income = new Income(
                        rs.getInt("transaction_id"),
                        rs.getString("category"),
                        rs.getDouble("amount"),
                        rs.getTimestamp("date"), // Use timestamp instead of date
                        userId,
                        rs.getString("description")); // Add description from database
                incomes.add(income);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return incomes;
    }

    /**
     * Get all transactions for a user
     * 
     * @param userId the user ID
     * @return list of transactions
     */
    public List<Transaction> getTransactionsByUserId(int userId) {
        List<Transaction> transactions = new ArrayList<>();

        // Get expenses
        transactions.addAll(getExpensesByUserId(userId));

        // Get incomes
        transactions.addAll(getIncomesByUserId(userId));

        // Sort by date and time (newest first), with transaction ID as tiebreaker
        transactions.sort((t1, t2) -> {
            int dateComparison = t2.getDate().compareTo(t1.getDate());
            if (dateComparison != 0) {
                return dateComparison;
            }
            // If dates are equal, sort by transaction ID (newer transactions have higher
            // IDs)
            int id1 = (t1 instanceof Expense) ? ((Expense) t1).getId() : ((Income) t1).getId();
            int id2 = (t2 instanceof Expense) ? ((Expense) t2).getId() : ((Income) t2).getId();
            return Integer.compare(id2, id1);
        });

        return transactions;
    }

    /**
     * Delete a transaction
     * 
     * @param transactionId the transaction ID to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteTransaction(int transactionId) {
        String sql = "DELETE FROM transactions WHERE transaction_id = ?";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, transactionId);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update an expense
     * 
     * @param expense the expense to update
     * @return true if successful, false otherwise
     */
    public boolean updateExpense(Expense expense) {
        String sql = "UPDATE transactions SET category_id = ?, amount = ?, description = ?, date = ? WHERE transaction_id = ?";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, getCategoryId(expense.getCategory(), "expense"));
            pstmt.setDouble(2, expense.getAmount());
            pstmt.setString(3, expense.getDescription());
            pstmt.setTimestamp(4, new java.sql.Timestamp(expense.getDate().getTime()));
            pstmt.setInt(5, expense.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update an income
     * 
     * @param income the income to update
     * @return true if successful, false otherwise
     */
    public boolean updateIncome(Income income) {
        String sql = "UPDATE transactions SET category_id = ?, amount = ?, description = ?, date = ? WHERE transaction_id = ?";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, getCategoryId(income.getCategory(), "income"));
            pstmt.setDouble(2, income.getAmount());
            pstmt.setString(3, income.getDescription());
            pstmt.setTimestamp(4, new java.sql.Timestamp(income.getDate().getTime()));
            pstmt.setInt(5, income.getId());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Get category ID from category name and type
     * 
     * @param categoryName the category name
     * @param type         the category type (income or expense)
     * @return the category ID, or 1 (default) if not found
     */
    private int getCategoryId(String categoryName, String type) {
        String sql = "SELECT category_id FROM categories WHERE name = ? AND type = ?";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, categoryName);
            pstmt.setString(2, type);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("category_id");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // If category not found, create it
        return createCategory(categoryName, type);
    }

    /**
     * Create a new category if it doesn't exist
     * 
     * @param categoryName the category name
     * @param type         the category type
     * @return the category ID
     */
    private int createCategory(String categoryName, String type) {
        String sql = "INSERT INTO categories (name, type, user_id) VALUES (?, ?, NULL)";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, categoryName);
            pstmt.setString(2, type);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        return generatedKeys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 1; // Default category ID if creation fails
    }

    /**
     * Get total amount by type for a user
     * 
     * @param userId the user ID
     * @param type   the transaction type
     * @return the total amount
     */
    public double getTotalAmountByType(int userId, String type) {
        String sql = "SELECT SUM(amount) as total FROM transactions WHERE user_id = ? AND type = ?";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, type);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    /**
     * Get total expenses for a user
     * 
     * @param userId the user ID
     * @return the total expenses
     */
    public double getTotalExpenses(int userId) {
        return getTotalAmountByType(userId, "expense");
    }

    /**
     * Get total income for a user
     * 
     * @param userId the user ID
     * @return the total income
     */
    public double getTotalIncome(int userId) {
        return getTotalAmountByType(userId, "income");
    }

    /**
     * Get all categories by type
     * 
     * @param type the category type (income or expense)
     * @return list of category names
     */
    public List<String> getCategoriesByType(String type) {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT name FROM categories WHERE type = ? ORDER BY CASE WHEN name = 'Other' THEN 1 ELSE 0 END, name";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, type);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                categories.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categories;
    }
}
