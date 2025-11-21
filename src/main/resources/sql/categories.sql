CREATE TABLE `categories` (
  `category_id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `type` enum('income','expense') NOT NULL,
  `user_id` int(11) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `categories`
--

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
(16, 'Other', 'income', NULL);

--
-- Indexes for dumped tables
--

--
-- Indexes for table `categories`
--
ALTER TABLE `categories`
  ADD PRIMARY KEY (`category_id`),
  ADD KEY `fk_categories_users_idx` (`user_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `categories`
--
ALTER TABLE `categories`
  MODIFY `category_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=17;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `categories`
--
ALTER TABLE `categories`
  ADD CONSTRAINT `fk_categories_users` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE NO ACTION ON UPDATE NO ACTION;
COMMIT;