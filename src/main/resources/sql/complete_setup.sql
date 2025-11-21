-- =============================================
-- BudgetMate Complete Database Setup Script
-- =============================================
-- This script creates all tables and inserts initial data

-- Create database (comment out if database already exists)
-- CREATE DATABASE IF NOT EXISTS expense_tracker CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
-- USE expense_tracker;

-- =============================================
-- 1. Users Table
-- =============================================
CREATE TABLE IF NOT EXISTS `users` (
  `user_id` INT(11) NOT NULL AUTO_INCREMENT,
  `email` VARCHAR(255) NOT NULL,
  `password_hash` VARCHAR(255) DEFAULT NULL,
  `google_id` VARCHAR(255) DEFAULT NULL COMMENT 'Google OAuth user ID for Google login',
  `login_method` ENUM('password', 'google') DEFAULT 'password' COMMENT 'Authentication method used (password or Google)',
  `profile_picture_url` VARCHAR(500) DEFAULT NULL COMMENT 'URL to user profile picture (from Google)',
  `last_login_at` TIMESTAMP NULL DEFAULT NULL COMMENT 'Timestamp of last successful login',
  `display_name` VARCHAR(255) DEFAULT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
  `is_active` TINYINT(1) DEFAULT 1,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `email_unique` (`email`),
  UNIQUE KEY `google_id_unique` (`google_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =============================================
-- 2. Categories Table
-- =============================================
CREATE TABLE IF NOT EXISTS `categories` (
  `category_id` INT(11) NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(100) NOT NULL,
  `type` ENUM('income','expense') NOT NULL,
  `user_id` INT(11) DEFAULT NULL,
  PRIMARY KEY (`category_id`),
  KEY `fk_categories_users_idx` (`user_id`),
  CONSTRAINT `fk_categories_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- Insert default categories
INSERT INTO `categories` (`category_id`, `name`, `type`, `user_id`) VALUES
-- Essential Expense Categories (10 total)
(1, 'Food and Drinks', 'expense', NULL),
(2, 'Transport', 'expense', NULL),
(3, 'Utilities', 'expense', NULL),
(4, 'Shopping', 'expense', NULL),
(5, 'Entertainment', 'expense', NULL),
(6, 'Health', 'expense', NULL),
(7, 'Education', 'expense', NULL),
(8, 'Housing/Rent', 'expense', NULL),
(9, 'Insurance', 'expense', NULL),
(10, 'Other', 'expense', NULL),

-- Essential Income Categories (6 total)
(11, 'Salary', 'income', NULL),
(12, 'Freelance', 'income', NULL),
(13, 'Investments', 'income', NULL),
(14, 'Business Income', 'income', NULL),
(15, 'Bonus', 'income', NULL),
(16, 'Other', 'income', NULL)
ON DUPLICATE KEY UPDATE name=VALUES(name);

-- =============================================
-- 3. Monthly Budgets Table
-- =============================================
CREATE TABLE IF NOT EXISTS `monthly_budgets` (
  `budget_id` INT(11) NOT NULL AUTO_INCREMENT,
  `user_id` INT(11) NOT NULL,
  `amount` DECIMAL(10,2) NOT NULL,
  `month_year` VARCHAR(7) NOT NULL,
  `created_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
  `updated_at` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP() ON UPDATE CURRENT_TIMESTAMP(),
  PRIMARY KEY (`budget_id`),
  UNIQUE KEY `user_month_unique` (`user_id`, `month_year`),
  KEY `fk_monthly_budgets_users_idx` (`user_id`),
  CONSTRAINT `fk_monthly_budgets_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =============================================
-- 4. User Banners Table
-- =============================================
CREATE TABLE IF NOT EXISTS `user_banners` (
  `id` INT(11) NOT NULL AUTO_INCREMENT,
  `user_id` INT(11) NOT NULL,
  `banner_path` VARCHAR(500) NOT NULL,
  `banner_name` VARCHAR(255) DEFAULT NULL,
  `upload_date` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
  `file_size` BIGINT(20) DEFAULT NULL,
  `dimensions` VARCHAR(20) DEFAULT NULL,
  `is_active` TINYINT(1) DEFAULT 1,
  PRIMARY KEY (`id`),
  KEY `fk_user_banners_users_idx` (`user_id`),
  CONSTRAINT `fk_user_banners_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =============================================
-- 5. Transactions Table
-- =============================================
CREATE TABLE IF NOT EXISTS `transactions` (
  `transaction_id` INT(11) NOT NULL AUTO_INCREMENT,
  `user_id` INT(11) NOT NULL,
  `category_id` INT(11) NOT NULL,
  `amount` DECIMAL(10,2) NOT NULL,
  `type` ENUM('income','expense') NOT NULL,
  `description` VARCHAR(500) DEFAULT NULL,
  `date` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP(),
  PRIMARY KEY (`transaction_id`),
  KEY `fk_transactions_users_idx` (`user_id`),
  KEY `fk_transactions_categories_idx` (`category_id`),
  CONSTRAINT `fk_transactions_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT `fk_transactions_categories` FOREIGN KEY (`category_id`) REFERENCES `categories` (`category_id`) ON DELETE NO ACTION ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- =============================================
-- Verification
-- =============================================
-- Show all created tables
SHOW TABLES;

-- Show category count
SELECT 
    COUNT(*) as total_categories,
    SUM(CASE WHEN type = 'expense' THEN 1 ELSE 0 END) as expense_categories,
    SUM(CASE WHEN type = 'income' THEN 1 ELSE 0 END) as income_categories
FROM categories;

-- Display all categories
SELECT category_id, name, type FROM categories ORDER BY type, category_id;

-- Show table structures
-- DESCRIBE users;
-- DESCRIBE categories;
-- DESCRIBE transactions;
-- DESCRIBE monthly_budgets;
-- DESCRIBE user_banners;

COMMIT;
