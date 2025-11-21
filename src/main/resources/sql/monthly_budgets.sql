-- =============================================
-- BudgetMate Monthly Budgets Table
-- =============================================
-- This table stores monthly budget goals for each user

CREATE TABLE IF NOT EXISTS `monthly_budgets` (
  `budget_id` int(11) NOT NULL AUTO_INCREMENT,
  `user_id` int(11) NOT NULL,
  `amount` decimal(10,2) NOT NULL,
  `month_year` varchar(7) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  PRIMARY KEY (`budget_id`),
  UNIQUE KEY `user_month_unique` (`user_id`, `month_year`),
  KEY `fk_monthly_budgets_users_idx` (`user_id`),
  CONSTRAINT `fk_monthly_budgets_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;