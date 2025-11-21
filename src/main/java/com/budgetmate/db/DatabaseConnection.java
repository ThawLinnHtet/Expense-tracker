package com.budgetmate.db;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Simple database connection test utility
 * Tests basic connectivity to the MySQL database
 */
public class DatabaseConnection {

    public static void main(String[] args) {
        DatabaseConnection test = new DatabaseConnection();
        boolean success = test.testConnection();

        if (success) {
            System.out.println("✅ Database connection test completed successfully");
        } else {
            System.err.println("❌ Database connection test failed");
        }
    }

    /**
     * Tests the database connection
     * 
     * @return true if connection successful, false otherwise
     */
    public boolean testConnection() {
        Properties props = loadProperties();
        if (props == null) {
            return false;
        }

        try {
            // Load the MySQL JDBC driver
            Class.forName(props.getProperty("db.driver"));

            // Attempt to connect to the database
            try (Connection connection = DriverManager.getConnection(
                    props.getProperty("db.url"),
                    props.getProperty("db.user"),
                    props.getProperty("db.password"))) {

                if (connection != null && !connection.isClosed()) {
                    System.out.println("📊 Connected to: " + connection.getCatalog());
                    System.out.println("🔧 Database: " + connection.getMetaData().getDatabaseProductName());
                    return true;
                }
            }
        } catch (ClassNotFoundException e) {
            System.err.println("❌ MySQL JDBC Driver not found");
        } catch (SQLException e) {
            System.err.println("❌ Database connection failed: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("❌ Unexpected error: " + e.getMessage());
        }

        return false;
    }

    /**
     * Loads database properties from configuration file
     */
    public Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream("database.properties")) {
            if (input == null) {
                return null;
            }
            props.load(input);
            return props;
        } catch (IOException e) {
            return null;
        }
    }
}
