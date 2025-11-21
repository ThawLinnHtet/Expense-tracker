package com.budgetmate.dao;

import com.budgetmate.db.DatabaseConnection;
import java.sql.*;
import java.util.Properties;

/**
 * Data Access Object for Banner entities
 */
public class BannerDAO {
    private DatabaseConnection dbConnection;

    public BannerDAO() {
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
     * Save a new banner for a user
     * 
     * @param userId     the user ID
     * @param bannerPath the relative path to the banner image
     * @param bannerName the name of the banner
     * @param fileSize   the size of the file in bytes
     * @param dimensions the dimensions of the image (e.g., "1920x400")
     * @return the generated banner ID if successful, -1 otherwise
     */
    public int saveBanner(int userId, String bannerPath, String bannerName, long fileSize, String dimensions) {
        String sql = "INSERT INTO user_banners (user_id, banner_path, banner_name, file_size, dimensions) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, bannerPath);
            pstmt.setString(3, bannerName);
            pstmt.setLong(4, fileSize);
            pstmt.setString(5, dimensions);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            // Silent error handling
        }

        return -1;
    }

    /**
     * Get the active banner path for a user
     * 
     * @param userId the user ID
     * @return the banner path if found, null otherwise
     */
    public String getActiveBanner(int userId) {
        String sql = "SELECT banner_path FROM user_banners WHERE user_id = ? AND is_active = TRUE ORDER BY upload_date DESC LIMIT 1";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getString("banner_path");
                }
            }
        } catch (SQLException e) {
            // Silent error handling
        }

        return null;
    }

    /**
     * Get the active banner ID for a user
     * 
     * @param userId the user ID
     * @return the banner ID if found, -1 otherwise
     */
    public int getActiveBannerId(int userId) {
        String sql = "SELECT id FROM user_banners WHERE user_id = ? AND is_active = TRUE ORDER BY upload_date DESC LIMIT 1";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            // Silent error handling
        }

        return -1;
    }

    /**
     * Set a banner as active for a user
     * 
     * @param userId   the user ID
     * @param bannerId the banner ID to set as active
     * @return true if successful, false otherwise
     */
    public boolean setActiveBanner(int userId, int bannerId) {
        // First, deactivate all banners for this user
        String deactivateSql = "UPDATE user_banners SET is_active = FALSE WHERE user_id = ?";
        String activateSql = "UPDATE user_banners SET is_active = TRUE WHERE id = ? AND user_id = ?";

        try (Connection conn = getConnection()) {
            // Deactivate all banners for the user
            try (PreparedStatement pstmt = conn.prepareStatement(deactivateSql)) {
                pstmt.setInt(1, userId);
                pstmt.executeUpdate();
            }

            // Activate the specified banner
            try (PreparedStatement pstmt = conn.prepareStatement(activateSql)) {
                pstmt.setInt(1, bannerId);
                pstmt.setInt(2, userId);
                int affectedRows = pstmt.executeUpdate();
                return affectedRows > 0;
            }
        } catch (SQLException e) {
            // Silent error handling
        }

        return false;
    }

    /**
     * Delete a banner by ID
     * 
     * @param bannerId the banner ID to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteBanner(int bannerId) {
        String sql = "DELETE FROM user_banners WHERE id = ?";

        try (Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bannerId);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            // Silent error handling
        }

        return false;
    }

    /**
     * Get all banners for a user
     * 
     * @param userId the user ID
     * @return ResultSet containing all banners for the user
     */
    public ResultSet getUserBanners(int userId) {
        String sql = "SELECT * FROM user_banners WHERE user_id = ? ORDER BY upload_date DESC";

        try {
            Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            return pstmt.executeQuery();
        } catch (SQLException e) {
            // Silent error handling
        }

        return null;
    }

    /**
     * Delete old banner files from the filesystem
     * 
     * @param bannerPath the path to the banner file to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteBannerFile(String bannerPath) {
        try {
            if (bannerPath != null && !bannerPath.isEmpty()) {
                java.io.File bannerFile = new java.io.File(bannerPath);
                if (bannerFile.exists()) {
                    boolean deleted = bannerFile.delete();
                    return deleted;
                } else {
                    return true; // Consider it "deleted" if it doesn't exist
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
