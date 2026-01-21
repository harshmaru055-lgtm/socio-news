-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Generation Time: Dec 14, 2025 at 04:07 PM
-- Server version: 10.4.32-MariaDB
-- PHP Version: 8.1.25

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `nixo_db`
--

-- --------------------------------------------------------

--
-- Table structure for table `news`
--

CREATE TABLE `news` (
  `id` int(11) NOT NULL,
  `sharer_id` int(11) DEFAULT NULL,
  `title` varchar(255) NOT NULL,
  `content` text NOT NULL,
  `image_url` varchar(255) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `likes` int(11) DEFAULT 0,
  `status` varchar(20) DEFAULT 'pending'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `news`
--

INSERT INTO `news` (`id`, `sharer_id`, `title`, `content`, `image_url`, `created_at`, `likes`, `status`) VALUES
(1, 1, 'Welcome to NIXO', 'Welcome to NIXO a trusted platform to share and read meaningful news. Stay informed and responsible.', '/Nixo/uploads/d3eaee35-77b9-4e1d-b279-968406593cbf.png', '2025-12-14 14:39:51', 3, 'pending'),
(2, 2, 'ISRO Successfully Tests New Rocket Engine', 'ISRO has successfully tested a new cryogenic rocket engine enhancing future space missions.', '/Nixo/uploads/b08c61d3-9d22-4f73-875a-326251c999de.png', '2025-12-14 14:39:51', 6, 'pending'),
(3, 2, 'India Sees Growth in Renewable Energy', 'India records a significant rise in solar and wind power capacity this year.', '/Nixo/uploads/fe956a06-18f7-44ed-81ec-fe5c655fbcef.png', '2025-12-14 14:39:51', 4, 'pending'),
(4, 2, 'Digital Payments Continue to Rise', 'UPI transactions in India reach a new all-time high in monthly usage.', '/Nixo/uploads/3f4a5d41-ecd6-405a-bd69-8c82c779cb53.png', '2025-12-14 14:39:51', 6, 'pending'),
(5, 3, 'New Education Policy Shows Positive Results', 'Students show improved learning outcomes under the updated education framework.', '/Nixo/uploads/f3e3217e-e538-478b-b97b-2f82a7326437.png', '2025-12-14 14:39:51', 2, 'pending'),
(6, 3, 'Cybersecurity Awareness Increases', 'More users are adopting two-factor authentication for online safety.', '/Nixo/uploads/85945216-38ad-4ba0-a67f-8a45a735bd41.png', '2025-12-14 14:39:51', 3, 'pending'),
(7, 3, 'Startup Ecosystem Expands in Tier-2 Cities', 'Smaller cities see increased startup funding and innovation.', '/Nixo/uploads/3f6109b5-3480-4628-9493-4aab67a81f83.png', '2025-12-14 14:39:51', 4, 'pending'),
(8, 4, 'Electric Vehicles Gain Popularity', 'EV adoption rises as charging infrastructure improves nationwide.', '/Nixo/uploads/3400a51e-c547-4b15-8a5a-01bc8a11c8d1.png', '2025-12-14 14:39:51', 3, 'pending'),
(9, 4, 'Healthcare Access Improves in Rural Areas', 'Telemedicine services help reach remote communities.', '/Nixo/uploads/5dc2290d-c105-4a1b-b394-0162d6c2c0ca.png', '2025-12-14 14:39:51', 2, 'pending'),
(10, 4, 'AI Adoption in Indian Businesses', 'Companies increasingly integrate AI tools for productivity.', '/Nixo/uploads/4b8e774e-4f41-49cb-a9f6-5e893f72c2cb.png', '2025-12-14 14:39:51', 4, 'pending');

-- --------------------------------------------------------

--
-- Table structure for table `news_likes`
--

CREATE TABLE `news_likes` (
  `id` int(11) NOT NULL,
  `news_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `news_likes`
--

INSERT INTO `news_likes` (`id`, `news_id`, `user_id`, `created_at`) VALUES
(1, 1, 2, '2025-12-14 09:31:31'),
(3, 2, 2, '2025-12-14 09:32:30'),
(4, 3, 2, '2025-12-14 09:32:36'),
(6, 2, 3, '2025-12-14 09:33:02'),
(7, 4, 3, '2025-12-14 09:33:08');

-- --------------------------------------------------------

--
-- Table structure for table `news_reports`
--

CREATE TABLE `news_reports` (
  `id` int(11) NOT NULL,
  `news_id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `reported_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `news_reports`
--

INSERT INTO `news_reports` (`id`, `news_id`, `user_id`, `reported_at`) VALUES
(1, 1, 2, '2025-12-14 09:31:42'),
(2, 4, 2, '2025-12-14 09:31:45'),
(3, 7, 2, '2025-12-14 09:31:49'),
(4, 1, 3, '2025-12-14 09:33:23'),
(5, 4, 3, '2025-12-14 09:33:29'),
(6, 5, 3, '2025-12-14 09:33:32'),
(7, 7, 3, '2025-12-14 09:33:35'),
(8, 4, 4, '2025-12-14 09:34:27');

-- --------------------------------------------------------

--
-- Table structure for table `role_master`
--

CREATE TABLE `role_master` (
  `role_id` int(11) NOT NULL,
  `role_name` varchar(50) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `role_master`
--

INSERT INTO `role_master` (`role_id`, `role_name`) VALUES
(1, 'admin'),
(3, 'receiver'),
(2, 'sharer');

-- --------------------------------------------------------

--
-- Table structure for table `sharer_requests`
--

CREATE TABLE `sharer_requests` (
  `id` int(11) NOT NULL,
  `user_id` int(11) NOT NULL,
  `reason` text DEFAULT NULL,
  `status` varchar(20) DEFAULT 'pending',
  `created_at` datetime DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `sharer_requests`
--

INSERT INTO `sharer_requests` (`id`, `user_id`, `reason`, `status`, `created_at`) VALUES
(1, 5, 'I want to share reliable and meaningful news on NIXO.', 'APPROVED', '2025-12-14 20:08:36'),
(2, 6, 'I am interested in contributing verified news.', 'REJECTED', '2025-12-14 20:08:36'),
(3, 7, 'I want to actively participate as a sharer.', 'PENDING', '2025-12-14 20:08:36'),
(4, 8, 'I follow current affairs and want to share them.', 'PENDING', '2025-12-14 20:08:36'),
(5, 9, 'I want to help spread factual information.', 'PENDING', '2025-12-14 20:08:36');

-- --------------------------------------------------------

--
-- Table structure for table `users`
--

CREATE TABLE `users` (
  `user_id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role_id` int(11) NOT NULL,
  `status` enum('active','inactive','pending') DEFAULT 'active',
  `created_at` datetime DEFAULT current_timestamp(),
  `updated_at` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Dumping data for table `users`
--

INSERT INTO `users` (`user_id`, `name`, `email`, `password`, `role_id`, `status`, `created_at`, `updated_at`) VALUES
(1, 'admin', 'admin@nixo.com', 'admin123', 1, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(2, 'krishna', 'krishna@nixo.com', 'krishna123', 2, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(3, 'harsh', 'harsh@nixo.com', 'harsh123', 2, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(4, 'amit', 'amit@nixo.com', 'amit123', 2, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(5, 'rahul', 'rahul@nixo.com', 'rahul123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(6, 'rohan', 'rohan@nixo.com', 'rohan123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(7, 'neha', 'neha@nixo.com', 'neha123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(8, 'priya', 'priya@nixo.com', 'priya123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(9, 'anita', 'anita@nixo.com', 'anita123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(10, 'suresh', 'suresh@nixo.com', 'suresh123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(11, 'ravi', 'ravi@nixo.com', 'ravi123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(12, 'vijay', 'vijay@nixo.com', 'vijay123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(13, 'kiran', 'kiran@nixo.com', 'kiran123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(14, 'meena', 'meena@nixo.com', 'meena123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(15, 'pooja', 'pooja@nixo.com', 'pooja123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(16, 'deepak', 'deepak@nixo.com', 'deepak123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(17, 'sunil', 'sunil@nixo.com', 'sunil123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(18, 'akash', 'akash@nixo.com', 'akash123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06'),
(19, 'manoj', 'manoj@nixo.com', 'manoj123', 3, 'active', '2025-12-14 20:08:06', '2025-12-14 20:08:06');

--
-- Indexes for dumped tables
--

--
-- Indexes for table `news`
--
ALTER TABLE `news`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_news_sharer` (`sharer_id`);

--
-- Indexes for table `news_likes`
--
ALTER TABLE `news_likes`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `ux_news_user` (`news_id`,`user_id`),
  ADD KEY `fk_nl_user` (`user_id`);

--
-- Indexes for table `news_reports`
--
ALTER TABLE `news_reports`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `news_id` (`news_id`,`user_id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `role_master`
--
ALTER TABLE `role_master`
  ADD PRIMARY KEY (`role_id`),
  ADD UNIQUE KEY `role_name` (`role_name`);

--
-- Indexes for table `sharer_requests`
--
ALTER TABLE `sharer_requests`
  ADD PRIMARY KEY (`id`),
  ADD KEY `user_id` (`user_id`);

--
-- Indexes for table `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`user_id`),
  ADD UNIQUE KEY `email` (`email`),
  ADD KEY `role_id` (`role_id`);

--
-- AUTO_INCREMENT for dumped tables
--

--
-- AUTO_INCREMENT for table `news`
--
ALTER TABLE `news`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=45;

--
-- AUTO_INCREMENT for table `news_likes`
--
ALTER TABLE `news_likes`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=8;

--
-- AUTO_INCREMENT for table `news_reports`
--
ALTER TABLE `news_reports`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- AUTO_INCREMENT for table `role_master`
--
ALTER TABLE `role_master`
  MODIFY `role_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT for table `sharer_requests`
--
ALTER TABLE `sharer_requests`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=14;

--
-- AUTO_INCREMENT for table `users`
--
ALTER TABLE `users`
  MODIFY `user_id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=30;

--
-- Constraints for dumped tables
--

--
-- Constraints for table `news`
--
ALTER TABLE `news`
  ADD CONSTRAINT `fk_news_sharer` FOREIGN KEY (`sharer_id`) REFERENCES `users` (`user_id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Constraints for table `news_likes`
--
ALTER TABLE `news_likes`
  ADD CONSTRAINT `fk_nl_news` FOREIGN KEY (`news_id`) REFERENCES `news` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_nl_user` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE;

--
-- Constraints for table `news_reports`
--
ALTER TABLE `news_reports`
  ADD CONSTRAINT `news_reports_ibfk_1` FOREIGN KEY (`news_id`) REFERENCES `news` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `news_reports_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE;

--
-- Constraints for table `sharer_requests`
--
ALTER TABLE `sharer_requests`
  ADD CONSTRAINT `sharer_requests_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`) ON DELETE CASCADE;

--
-- Constraints for table `users`
--
ALTER TABLE `users`
  ADD CONSTRAINT `users_ibfk_1` FOREIGN KEY (`role_id`) REFERENCES `role_master` (`role_id`) ON DELETE CASCADE ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
