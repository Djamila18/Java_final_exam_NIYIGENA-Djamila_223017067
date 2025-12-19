-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1:3306
-- Generation Time: Dec 19, 2025 at 08:30 PM
-- Server version: 8.3.0
-- PHP Version: 8.2.18

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Database: `research_platform`
--

-- --------------------------------------------------------

--
-- Table structure for table `datasets`
--

DROP TABLE IF EXISTS `datasets`;
CREATE TABLE IF NOT EXISTS `datasets` (
  `id` int NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `description` text,
  `data_type` varchar(100) DEFAULT NULL,
  `file_size` double DEFAULT NULL,
  `file_format` varchar(50) DEFAULT NULL,
  `access_level` varchar(50) DEFAULT 'Private',
  `created_date` varchar(50) DEFAULT NULL,
  `project_id` int DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_datasets_project` (`project_id`),
  KEY `fk_datasets_researcher` (`created_by`)
) ENGINE=MyISAM AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `datasets`
--

INSERT INTO `datasets` (`id`, `name`, `description`, `data_type`, `file_size`, `file_format`, `access_level`, `created_date`, `project_id`, `created_by`, `created_at`) VALUES
(4, 'Student Research Submissions 2024Student Research Submissions 2024', 'A collection of student research proposals submitted during the 2024 academic year.', 'Text Documents', 85, 'PDF', 'Restricted', '2024-01-01', 1, 1, '2025-11-30 20:55:38'),
(5, 'Supervisor Feedback Records', 'Dataset containing comments, corrections, and review notes provided by supervisors.', 'Text', 32, 'DOCX', 'Private', '2025-01-05', 5, 1, '2025-11-30 20:58:01'),
(6, 'Research Progress Reports', 'Student weekly progress submissions showing the stages of their work.', 'Reports', 58, 'PDF', 'Restricted', '2024-12-22', 6, 1, '2025-11-30 21:00:00'),
(7, 'Uploaded Research Chapters', 'A dataset comprising draft chapters uploaded by students for review.', 'Documents', 110, 'DOCX', 'Private', '2023-09-08', 7, 1, '2025-11-30 21:02:19'),
(8, 'Final Research Projects Archive', 'A complete set of final projects approved by supervisors.', 'PDF Files', 142, 'PDF', 'Public', '2024-10-03', 8, 1, '2025-11-30 21:04:06'),
(9, 'Research Topic Submissions', 'Dataset with all proposed research titles submitted by students', 'Text', 12, 'CSV', 'Internal', '2025-01-20', 9, 1, '2025-11-30 21:07:43'),
(10, 'System Activity Logs', 'Logs capturing user actions include: log-in, uploads and feedback.', 'Log Data', 24, 'JSON', 'Private', '2024-01-01', 10, 1, '2025-11-30 21:09:41'),
(11, 'Student Profile Information', 'Dataset containing student registration information along with research-related data.', 'Structured Records', 26, 'CSV', 'Restricted', '2024-04-08', 11, 1, '2025-11-30 21:11:57'),
(12, 'Supervisor List and Workload', 'Information about supervisors, departments, and number of assigned students', 'Structured Data', 66, 'XLSX', 'Private', '2022-09-01', 12, 1, '2025-11-30 21:14:24'),
(13, 'Research Meeting Schedules', 'Dates and times of meetings, and notes of consultations between supervisor and student.', 'Text + Tables', 18, 'XLSX', 'Public', '2025-02-14', 13, 1, '2025-11-30 21:16:32');

-- --------------------------------------------------------

--
-- Table structure for table `experiments`
--

DROP TABLE IF EXISTS `experiments`;
CREATE TABLE IF NOT EXISTS `experiments` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `objective` text,
  `methodology` text,
  `procedure_details` text,
  `results` text,
  `conclusion` text,
  `status` varchar(50) DEFAULT 'Pending',
  `start_date` varchar(50) DEFAULT NULL,
  `end_date` varchar(50) DEFAULT NULL,
  `project_id` int DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_experiments_project` (`project_id`),
  KEY `fk_experiments_researcher` (`created_by`)
) ENGINE=MyISAM AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `experiments`
--

INSERT INTO `experiments` (`id`, `title`, `objective`, `methodology`, `procedure_details`, `results`, `conclusion`, `status`, `start_date`, `end_date`, `project_id`, `created_by`, `created_at`) VALUES
(6, 'Experiment on Student Login Activity', 'To observe peak login hours for users on the platform.', 'Analyzing system log entries for 30 days.', 'Collected login timestamps and grouped them by time of day.', 'Most of the logins occurred between 9:00 AM and 2:00 PM.', 'Students primarily use the platform during class hours.', 'Completed', '2025-01-02', '2025-01-31', 2, 1, '2025-11-30 21:24:37'),
(5, 'File Upload Speed Testing on the Platform', 'To measure how fast different file types upload.', 'Uploading sample files of different sizes, noting upload duration.', 'Used PDF, DOCX, and JPG files, which range between 1MB and 20MB, and noted how long each took to upload.', 'Small files uploaded instantly while files over 10MB took longer', 'The upload feature does work, though it needs optimization for bigger files.', 'Completed', '2024-11-05', '2024-12-31', 1, 1, '2025-11-30 21:22:12'),
(7, 'Testing the Supervisor Feedback Notification', 'To check if notifications reach students on time.', 'Sending test feedback messages and tracking delivery time.', 'Three students were selected, and while monitoring notification response, feedback was uploaded', 'Notifications were delivered instantly with no errors.', 'The notification feature is reliable.', 'In Progress', '2024-01-09', '2024-11-12', 3, 1, '2025-11-30 21:26:56'),
(8, 'Experiment: Version Tracking on Documents', 'To check how well the system handles multiple revisions of a file.', 'Uploading several revisions of the same file.', 'A student has uploaded 5 versions of one chapter, and each has been tracked correctly by the system.', 'All the versions were saved and appropriately labeled.', 'Version control works smoothly.', 'Planned', '2024-12-10', '2024-12-22', 4, 1, '2025-11-30 21:29:19'),
(9, 'Progress Update Feature Testing - Research', 'Check how progress stages appear on the dashboard.', 'Update progress from stage 1 to 5 and view changes.', 'Each stage has been updated manually and the dashboard refreshed to check accuracy.', 'Progress indicators updated correctly each time.', 'The progress-tracking module is working well.', 'In Progress', '2025-01-15', '2025-01-25', 5, 1, '2025-11-30 21:31:51'),
(10, 'Experiment - Search Function Performance', 'To test how quickly the search tool returns results.', 'Topics, students, and supervisors can be searched using keywords', 'Performed 20 different searches and recorded response time', 'The average search response took less than two seconds', 'The search system is fast and efficient.', 'In Progress', '2025-02-10', '2025-03-05', 6, 1, '2025-11-30 21:34:46'),
(11, 'Checking System Behavior Under Multiple Users', 'For load testing of platforms with multiple logins simultaneously', 'Simulating multiple users accessing the system', 'Used 10 test accounts to log in and upload files at the same time', 'The system handled the actions without crashes.', 'It supports moderate traffic quite well.', 'Cancelled', '2025-01-10', '2025-01-18', 7, 1, '2025-11-30 21:37:40'),
(12, 'Testing Research Topic Approval Workflow', 'To check the steps of approval from submission to supervisor acceptance', 'Following the approval chain and submitting sample topics.', 'A topic was submitted, reviewed by a supervisor, and approved within the system.', 'All approval stages were completed successfully without errors.', 'The topic approval workflow is stable', 'Completed', '2021-09-01', '2024-11-10', 8, 1, '2025-11-30 21:40:10'),
(13, 'Experiment on System File Download Speed', 'To compare the download speed for various file formats', 'Downloading files with PDF, DOCX, and ZIP formats while measuring time taken.', 'All files were downloaded 3 times each and average times recorded.', 'PDF and DOCX files downloaded quickly, whereas ZIP files took a little longer.', 'Downloading speed is good and consistent', 'Planned', '2024-11-20', '2024-12-02', 9, 1, '2025-11-30 21:46:18'),
(14, 'Testing Communication Channel Between Students and Supervisors', 'Ensuring messages are delivered correctly within the system', 'Sending test messages both ways', 'Five messages were sent from student accounts and five from supervisor accounts.', 'All messages were delivered instantly.', 'The messaging feature is working as expected.', 'Cancelled', '2025-02-03', '2025-02-12', 10, 1, '2025-11-30 21:49:19');

-- --------------------------------------------------------

--
-- Table structure for table `funding`
--

DROP TABLE IF EXISTS `funding`;
CREATE TABLE IF NOT EXISTS `funding` (
  `id` int NOT NULL AUTO_INCREMENT,
  `grant_number` varchar(100) NOT NULL,
  `source` varchar(150) NOT NULL,
  `amount` double NOT NULL,
  `start_date` varchar(50) DEFAULT NULL,
  `end_date` varchar(50) DEFAULT NULL,
  `status` varchar(50) DEFAULT 'Pending',
  `project_id` int DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_funding_project` (`project_id`),
  KEY `fk_funding_researcher` (`created_by`)
) ENGINE=MyISAM AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `funding`
--

INSERT INTO `funding` (`id`, `grant_number`, `source`, `amount`, `start_date`, `end_date`, `status`, `project_id`, `created_by`, `created_at`) VALUES
(4, '001', 'University Research Office', 1500000, '2024-01-01', '2024-12-31', 'Completed', 1, 1, '2025-12-01 08:35:11'),
(5, '002', 'Rwanda Science Fund', 2000000, '2024-03-01', '2024-10-15', 'Active', 2, 1, '2025-12-01 08:37:19'),
(6, '003', 'Private Sponsor', 3000000, '2023-11-05', '2024-02-20', 'Completed', 3, 1, '2025-12-01 08:38:41'),
(7, '004', 'ICT Innovation Fund', 800000, '2024-04-12', '2025-01-10', 'Pending', 4, 1, '2025-12-01 08:40:04'),
(8, '005', 'Community Development Partner', 3500000, '2023-09-01', '2023-12-20', 'Completed', 5, 1, '2025-12-01 08:41:54'),
(9, '006', 'Ministry of Education', 2300000, '2024-06-05', '2024-12-31', 'Active', 6, 1, '2025-12-01 08:43:03'),
(10, '007', 'Local Company Support', 9500000, '2021-09-01', '2022-01-02', 'Rejected', 7, 1, '2025-12-01 08:44:49'),
(11, '008', 'International Research Group', 800000, '2023-05-09', '2024-12-31', 'Cancelled', 8, 1, '2025-12-01 08:45:53'),
(12, '009', 'Student Innovation Grant', 350000, '2025-03-02', '2025-12-28', 'Pending', 9, 1, '2025-12-01 08:47:24'),
(13, '0010', 'Research Collaboration Fund', 1800000, '2024-05-15', '2025-02-10', 'Pending', 10, 1, '2025-12-01 08:49:11');

-- --------------------------------------------------------

--
-- Table structure for table `projects`
--

DROP TABLE IF EXISTS `projects`;
CREATE TABLE IF NOT EXISTS `projects` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `description` text,
  `status` varchar(50) DEFAULT 'Planning',
  `start_date` date DEFAULT NULL,
  `end_date` date DEFAULT NULL,
  `budget` decimal(15,2) DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_projects_researcher` (`created_by`)
) ENGINE=MyISAM AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `projects`
--

INSERT INTO `projects` (`id`, `title`, `description`, `status`, `start_date`, `end_date`, `budget`, `created_by`, `created_at`) VALUES
(8, 'Library Management System', 'System assisting in managing books, students, borrowing, and return in the library of a school or college.', 'Completed', '2025-01-10', '2025-03-05', 5000000.00, 1, '2025-11-28 08:18:01'),
(11, 'Hostel Management System', 'A simple system that manages hostel rooms, their occupants, payments, and the availability of rooms.', 'Completed', '2024-11-25', '2025-01-15', 600000.00, 1, '2025-11-28 08:24:35'),
(9, 'Student Attendance Tracking System', 'A digital system for recording day-to-day student attendance and creating reports for teachers.', 'On Hold', '2025-02-01', '2025-05-30', 350000.00, 1, '2025-11-28 08:20:34'),
(10, 'Online Course Registration System Description:', 'A web-based platform that will enable students to register for courses online and their lecturers to approve them.', 'Planning', '2025-04-01', '2025-06-20', 400000.00, 1, '2025-11-28 08:22:43'),
(12, 'School Fees Management System', 'Module for keeping track of students\' payments, balances, receipts, and financial reports.', 'On Hold', '2025-02-15', '2025-06-10', 550000.00, 1, '2025-11-28 08:26:52'),
(13, 'Inventory Management System', 'An inventory control system to maintain the store/office stock of items, their respective quantities, suppliers, and usage.', 'Planning', '2024-03-20', '2024-07-18', 4500000.00, 1, '2025-11-28 08:28:21'),
(14, 'Basic E-Learning Platform', 'A platform where study materials, notes, and assignments are uploaded, and can be accessed anytime by the students.', 'Active', '2024-01-07', '2025-06-05', 700000.00, 1, '2025-11-28 08:30:12'),
(15, 'Clinic Patient Record System', 'A basic system to store information regarding patients, treatments, appointments, and doctor details.', 'Completed', '2024-12-10', '2025-02-20', 8000000.00, 1, '2025-11-28 08:31:33'),
(16, 'Small Business Point of Sale System', 'A simple POS for shops to record sales, manage items, print receipts, and generate reports.', 'Active', '2025-02-05', '2025-05-25', 650000.00, 1, '2025-11-28 08:35:18');

-- --------------------------------------------------------

--
-- Table structure for table `publications`
--

DROP TABLE IF EXISTS `publications`;
CREATE TABLE IF NOT EXISTS `publications` (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(255) NOT NULL,
  `authors` varchar(255) NOT NULL,
  `journal` varchar(255) DEFAULT NULL,
  `publication_date` varchar(50) DEFAULT NULL,
  `volume` varchar(50) DEFAULT NULL,
  `issue` varchar(50) DEFAULT NULL,
  `pages` varchar(50) DEFAULT NULL,
  `doi` varchar(255) DEFAULT NULL,
  `abstract` text,
  `status` varchar(50) DEFAULT 'Draft',
  `project_id` int DEFAULT NULL,
  `created_by` int DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `fk_publications_project` (`project_id`),
  KEY `fk_publications_researcher` (`created_by`)
) ENGINE=MyISAM AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `publications`
--

INSERT INTO `publications` (`id`, `title`, `authors`, `journal`, `publication_date`, `volume`, `issue`, `pages`, `doi`, `abstract`, `status`, `project_id`, `created_by`, `created_at`) VALUES
(5, 'Improving Data Management in University Research Projects', 'Niyigena Djamila, Uwiragiye Sumaya', 'Rwanda Journal of Information Technology', '2024-11-12', '6', '2', '45–52', '10.1234/rjit.2024.062', 'The paper discusses the challenges faced in managing research activities at the university level and proposes a simple digital system for better organization, storage, and monitoring of the research work', 'Published', 63, 1, '2025-11-28 08:47:24'),
(6, 'A Review of Digital Platforms Used in Academic Research', 'Niyigena Djamila, Uwamahoro Ange', 'East African Science Review', '2025-01-08', '4', '1', '18–29', '10.2456/easr.2025.4118', 'The study reviews common digital tools currently at the disposal of students and researchers in respect of their strengths and weaknesses, while also making suggestions for improvements in local institutions.', 'Published', 63, 1, '2025-11-28 08:49:52'),
(7, 'Student–Supervisor Communication in Research Work', 'Ishimwe Kenny Omega, Irakoze Kelly Alpfa', 'African Journal of Education and ICT', '2025-10-20', '2', '3', '70–79', '10.5678/aject.2024.2370', 'This article focuses on how communication issues affect the progress of research and suggests a simple messaging system in support of timeliness with feedback.', 'Accepted', 50, 1, '2025-11-28 08:52:19'),
(8, 'Challenges Facing Research Document Storage in Higher Learning', 'Rwema Olivier, Habimana Jean Pierri', 'ICT and Innovation Journal', '2023-12-01', '7', '4', '100–110', '10.3311/icti.2024.74100', 'The publication studies issues created by paper-based document storage and recommends switching to structured digital repositories.', 'Submitted', 45, 1, '2025-11-28 08:55:19'),
(9, 'Evaluating Research Progress Tracking Tools', 'Djamila Niyigena , Esther Chance', 'Open ICT Journal', '2022-09-08', '4', '3', '33–41', '10.9988/oict.2025.5133', 'This study assesses a few tracking systems used in universities and highlights key features that are helpful in enhancing monitoring of students\' projects.', 'Published', 62, 1, '2025-11-28 08:57:32'),
(10, 'Using Digital Platforms to Reduce Research Delays', 'Mukanoheli Honolyne, Mutoni henriette', 'Modern Education Systems', '2025-01-30', '3', '2', '22-55', '10.4545/jmes.2025.3212', 'The paper explains how the adoption of efficient online platforms that support reminders and structured workflows can reduce delays in research submission.', 'Draft', 58, 1, '2025-11-28 09:00:43'),
(11, 'Analysis of User Requirements for a Research Management System', 'Niyongira Marcella, Uwiragiye Sumaya, Rukundo Frank', 'Rwanda ICT Research Bulletin', '2024-09-18', '8', '5', '44-88', '10.2244/rictb.2024.115', 'The paper analyzes the needs of students and supervisors in the management of research tasks, as well as provides a set of basic requirements necessary for building a research platform', 'Under Review', 63, 1, '2025-11-28 09:03:49'),
(12, 'Data Security Considerations in Academic Research Systems', 'Mugisha Derrick , Reon Ngenzi', 'Computing and Security', '2025-02-22', '8', '1', '60–68', '10.7789/jcs.2025.8160', 'This publication discusses the importance of securing student research documents and provides some simple security practices suitable for university platforms.', 'Draft', 63, 1, '2025-11-28 09:06:42'),
(13, 'the Role of Digital Tools in Supporting Research Supervision', 'Djamila Niyigena, Ntezimana Coloneille', 'Academic Technology Review', '2024-11-05', '9', '3', '33-34', '10.3344/atr.2024.9325', 'The study elaborates on how the digital tools can be helpful for supervisors in following up with students, giving quicker feedback, and managing one\'s workload.', 'Published', 63, 1, '2025-11-28 09:17:14'),
(14, 'Student Research Projects', 'Rukundo Frank , Derrick Mukunzi', 'Applied Developing a Simple Platform for Managing  ICT', '2021-09-05', '7', '6', '11-58', '10.8890/ijaict.2025.6190', 'This paper presents the design approach of a basic research management platform that targets enhancement in research organization by cutting down on manual processes.', 'Under Review', 63, 1, '2025-11-28 09:25:10');

-- --------------------------------------------------------

--
-- Table structure for table `researchers`
--

DROP TABLE IF EXISTS `researchers`;
CREATE TABLE IF NOT EXISTS `researchers` (
  `id` int NOT NULL AUTO_INCREMENT,
  `full_name` varchar(100) NOT NULL,
  `first_name` varchar(50) DEFAULT NULL,
  `last_name` varchar(50) DEFAULT NULL,
  `username` varchar(50) NOT NULL,
  `email` varchar(100) NOT NULL,
  `password` varchar(255) NOT NULL,
  `department` varchar(100) DEFAULT NULL,
  `role` varchar(50) DEFAULT 'Researcher',
  `created_at` datetime DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `email` (`email`)
) ENGINE=MyISAM AUTO_INCREMENT=18 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

--
-- Dumping data for table `researchers`
--

INSERT INTO `researchers` (`id`, `full_name`, `first_name`, `last_name`, `username`, `email`, `password`, `department`, `role`, `created_at`) VALUES
(7, 'Niyigena Djamila', 'Niyigena', 'Djamila', 'djaja', 'niyigenadjamillah@gmail.com', '456789', 'business information technology', 'Student', '2025-12-01 10:17:47'),
(5, 'Djamilla Niyigena', 'Djamilla', 'Niyigena', 'a', 'a@gmail.com', '123456', NULL, 'Researcher', '2025-11-27 18:23:09'),
(6, 'admin', 'admin', '', 'admin', 'admin@gmail.com', '123456', 'ICT', 'Professor', '2025-11-27 18:46:12'),
(8, 'Uwiragiye Sumaya', 'Uwiragiye', 'Sumaya', 'Sumaya', 'uwiragiyesumaya@gmail.com', 'sumaya123', 'Data science', 'Professor', '2025-12-01 10:58:06'),
(9, 'RWEMA FRANK', 'RWEMA', 'FRANK', 'FRANC', 'rukundo@gmail.com', 'RUKUNDO123', 'IT', 'Lab Technician', '2025-12-01 11:01:13'),
(10, 'ISHIMWE KENNY OMEGA', 'ISHIMWE', 'KENNY OMEGA', 'OMEGA', 'ISHIMWE@GMAIL.COM', 'KENNY123', 'DOCTOR', 'Research Assistant', '2025-12-01 11:04:16'),
(11, 'IRAKOZE KELLY ALPFA', 'IRAKOZE', 'KELLY ALPFA', 'KELLY', 'IRAKOZE@GMAIL.COM', 'ALFA123', 'ENGINEER', 'Student', '2025-12-01 11:05:27'),
(12, 'MANZI LEON', 'MANZI', 'LEON', 'LEON', 'MANZI@GMAIL.COM', 'MANZI345', 'MANAGER', 'Professor', '2025-12-01 11:07:16'),
(13, 'MUGISHA DERRICK', 'MUGISHA', 'DERRICK', 'DERRICK', 'DERRICK@GMAIL.COM', 'MUGISHA123', 'IT', 'Lab Technician', '2025-12-01 11:08:51'),
(14, 'BUGINGO EMMANUEL', 'BUGINGO', 'EMMANUEL', 'EMMANUEL', 'BUGINGO@GMAIL.COM', 'BUGINGO123', 'BIT', 'Professor', '2025-12-01 11:10:01'),
(15, 'GIHOZO SANDRINE', 'GIHOZO', 'SANDRINE', 'SANDRINE', 'GIHOZO@GMAIL.COM', 'GIHOZO78', 'ACCOUNTANT', 'Student', '2025-12-01 11:11:01'),
(16, 'MUNEZERO Enock', 'MUNEZERO', 'Enock', 'enockmunezero', 'enock@gmail.com', 'enock12', 'user', 'Professor', '2025-12-09 21:01:56'),
(17, 'niyogisubizo benoit', 'niyogisubizo', 'benoit', 'guzman', 'benoitguz05@gmail.com', 'guzman12', 'computer science', 'Student', '2025-12-13 11:55:02');
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
