-- =============================================
-- BudgetMate Users Table
-- =============================================
-- This table stores all user information including Google OAuth support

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