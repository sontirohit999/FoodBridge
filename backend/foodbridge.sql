-- MySQL dump 10.13  Distrib 8.0.21, for Win64 (x86_64)
--
-- Host: localhost    Database: foodbridge
-- ------------------------------------------------------
-- Server version	8.0.21

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `foodbridge`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `foodbridge` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `foodbridge`;

--
-- Table structure for table `donation_verifications`
--

DROP TABLE IF EXISTS `donation_verifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `donation_verifications` (
  `verification_id` bigint NOT NULL AUTO_INCREMENT,
  `pickup_id` bigint NOT NULL,
  `donor_confirmed_qty` decimal(10,2) NOT NULL,
  `recipient_confirmed_qty` decimal(10,2) NOT NULL,
  `proof_url` varchar(255) DEFAULT NULL,
  `verified_at` datetime DEFAULT NULL,
  `discrepancy_note` varchar(255) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`verification_id`),
  UNIQUE KEY `pickup_id` (`pickup_id`),
  CONSTRAINT `donation_verifications_ibfk_1` FOREIGN KEY (`pickup_id`) REFERENCES `pickups` (`pickup_id`),
  CONSTRAINT `donation_verifications_chk_1` CHECK ((`donor_confirmed_qty` >= 0)),
  CONSTRAINT `donation_verifications_chk_2` CHECK ((`recipient_confirmed_qty` >= 0))
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `donation_verifications`
--

LOCK TABLES `donation_verifications` WRITE;
/*!40000 ALTER TABLE `donation_verifications` DISABLE KEYS */;
INSERT INTO `donation_verifications` VALUES (8,10,8.00,7.50,'https://example.com/proof/2','2026-12-18 13:47:45','0.50 KG food missing during collection','2026-12-18 08:17:45'),(9,13,10.00,10.00,'https://example.com/proof/3','2026-12-18 13:47:45',NULL,'2026-12-18 08:17:45'),(10,9,5.00,25.00,'https://example.com/proof/4','2026-12-18 14:00:00',NULL,'2026-12-18 08:22:22'),(13,14,5.00,15.00,'https://example.com/proof.jpg','2026-12-20 12:00:00',NULL,'2026-12-18 09:14:36');
/*!40000 ALTER TABLE `donation_verifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `food_listings`
--

DROP TABLE IF EXISTS `food_listings`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `food_listings` (
  `listing_id` bigint NOT NULL AUTO_INCREMENT,
  `donor_org_id` bigint NOT NULL,
  `title` varchar(255) NOT NULL,
  `category` varchar(255) DEFAULT NULL,
  `quantity` decimal(10,2) NOT NULL,
  `unit` varchar(255) DEFAULT NULL,
  `prepared_at` datetime NOT NULL,
  `expiry_at` datetime NOT NULL,
  `storage_notes` varchar(255) DEFAULT NULL,
  `allergens` varchar(255) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `location` varchar(255) NOT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`listing_id`),
  KEY `donor_org_id` (`donor_org_id`),
  KEY `idx_listing_status` (`status`),
  KEY `idx_listing_expiry` (`expiry_at`),
  KEY `idx_listing_category` (`category`),
  CONSTRAINT `food_listings_ibfk_1` FOREIGN KEY (`donor_org_id`) REFERENCES `organizations` (`organization_id`),
  CONSTRAINT `food_listings_chk_1` CHECK ((`quantity` > 0)),
  CONSTRAINT `food_listings_chk_2` CHECK ((`expiry_at` > `prepared_at`)),
  CONSTRAINT `food_listings_chk_3` CHECK ((`status` in (_utf8mb4'DRAFT',_utf8mb4'AVAILABLE',_utf8mb4'RESERVED',_utf8mb4'PICKUP_CONFIRMED',_utf8mb4'COLLECTED',_utf8mb4'VERIFIED',_utf8mb4'CANCELLED',_utf8mb4'EXPIRED')))
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `food_listings`
--

LOCK TABLES `food_listings` WRITE;
/*!40000 ALTER TABLE `food_listings` DISABLE KEYS */;
INSERT INTO `food_listings` VALUES (1,1,'Vegetable Rice','RICE',25.00,'KG','2026-12-17 08:00:00','2026-12-17 18:00:00','Keep refrigerated','None specified','AVAILABLE','Benz Circle, Vijayawada','2026-12-17 05:54:08','2026-12-17 05:54:08'),(2,1,'Vegetable Rice','COOKED_FOOD',25.00,'KGs','2026-12-18 09:00:00','2026-12-18 18:00:00','Keep refrigerated','None','AVAILABLE','Vijayawada','2026-12-18 06:20:15','2026-12-18 06:26:36'),(4,1,'Fresh Vegetable Rice','COOKED_FOOD',25.00,'KG','2026-12-18 11:00:00','2026-12-19 10:00:00','Keep refrigerated','None','AVAILABLE','Benz Circle, Vijayawada','2026-12-18 08:41:53','2026-12-18 08:41:53'),(5,1,'Vegetable Rice','COOKED_FOOD',25.00,'KG','2026-12-18 09:00:00','2026-12-19 12:00:00','Keep refrigerated','None','AVAILABLE','Benz Circle, Vijayawada','2026-12-18 09:56:42','2026-12-18 09:56:42'),(6,1,'Fresh Vegetable Rice','COOKED_FOOD',50.00,'KG','2026-12-18 09:00:00','2026-12-19 12:00:00','Keep refrigerated','None','AVAILABLE','Vijayawada','2026-12-18 10:12:14','2026-12-18 10:12:14'),(7,1,'Reeali','Bakery',1.00,'kg','2026-12-19 10:12:00','2026-12-20 11:12:00','Come fast','Nuts','DRAFT','Vijayawada','2026-12-19 05:43:05','2026-12-19 05:43:05');
/*!40000 ALTER TABLE `food_listings` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `moderation_cases`
--

DROP TABLE IF EXISTS `moderation_cases`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `moderation_cases` (
  `case_id` bigint NOT NULL AUTO_INCREMENT,
  `action` varchar(255) NOT NULL,
  `created_at` datetime(6) DEFAULT NULL,
  `feedback` varchar(2000) DEFAULT NULL,
  `issue_type` varchar(255) NOT NULL,
  `listing_title` varchar(255) DEFAULT NULL,
  `notes` varchar(2000) DEFAULT NULL,
  `organization_name` varchar(255) DEFAULT NULL,
  `resolution` varchar(255) NOT NULL,
  `subject_email` varchar(255) DEFAULT NULL,
  `subject_name` varchar(255) DEFAULT NULL,
  `subject_role` varchar(255) DEFAULT NULL,
  `listing_id` bigint DEFAULT NULL,
  `organization_id` bigint DEFAULT NULL,
  `subject_user_id` bigint DEFAULT NULL,
  PRIMARY KEY (`case_id`),
  KEY `FKfeo2dis1brg35oe7xwhxmk4gd` (`listing_id`),
  KEY `FKf9kh2yd1hecai3fqljnnhnit0` (`organization_id`),
  KEY `FK3ji3f4decp9741b8m9cdf3v5d` (`subject_user_id`),
  CONSTRAINT `FK3ji3f4decp9741b8m9cdf3v5d` FOREIGN KEY (`subject_user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `FKf9kh2yd1hecai3fqljnnhnit0` FOREIGN KEY (`organization_id`) REFERENCES `organizations` (`organization_id`),
  CONSTRAINT `FKfeo2dis1brg35oe7xwhxmk4gd` FOREIGN KEY (`listing_id`) REFERENCES `food_listings` (`listing_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `moderation_cases`
--

LOCK TABLES `moderation_cases` WRITE;
/*!40000 ALTER TABLE `moderation_cases` DISABLE KEYS */;
/*!40000 ALTER TABLE `moderation_cases` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `notifications`
--

DROP TABLE IF EXISTS `notifications`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `notifications` (
  `notification_id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `type` varchar(255) DEFAULT NULL,
  `message` varchar(255) DEFAULT NULL,
  `read_at` datetime DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`notification_id`),
  KEY `idx_notification_user` (`user_id`),
  CONSTRAINT `notifications_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `notifications`
--

LOCK TABLES `notifications` WRITE;
/*!40000 ALTER TABLE `notifications` DISABLE KEYS */;
INSERT INTO `notifications` VALUES (1,1,'RESERVATION','Your food reservation has been confirmed. Enjoy everybody','2026-12-18 19:29:06','2026-12-18 09:49:55'),(2,1,'RESERVATION','Your food reservation has been confirmed.',NULL,'2026-12-18 13:55:33'),(3,2,'PICKUP_ASSIGNED','A food pickup has been assigned to you. Pickup ID: 9',NULL,'2026-12-18 14:17:38'),(4,1,'FOOD_COLLECTED','Food has been collected for listing: Vegetable Rice',NULL,'2026-12-18 14:27:25'),(5,2,'FOOD_COLLECTED','Your reserved food has been collected successfully.',NULL,'2026-12-18 14:27:25'),(6,3,'FOOD_COLLECTED','Your reserved food has been collected successfully.',NULL,'2026-12-18 14:27:25');
/*!40000 ALTER TABLE `notifications` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `organization_members`
--

DROP TABLE IF EXISTS `organization_members`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `organization_members` (
  `organization_id` bigint NOT NULL,
  `user_id` bigint NOT NULL,
  `member_role` varchar(255) DEFAULT NULL,
  `joined_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`organization_id`,`user_id`),
  KEY `user_id` (`user_id`),
  CONSTRAINT `organization_members_ibfk_1` FOREIGN KEY (`organization_id`) REFERENCES `organizations` (`organization_id`),
  CONSTRAINT `organization_members_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `organization_members_chk_1` CHECK ((`member_role` in (_utf8mb4'DONOR',_utf8mb4'RECIPIENT',_utf8mb4'VOLUNTEER')))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `organization_members`
--

LOCK TABLES `organization_members` WRITE;
/*!40000 ALTER TABLE `organization_members` DISABLE KEYS */;
INSERT INTO `organization_members` VALUES (1,1,'DONOR','2026-12-18 06:09:15'),(1,8,'DONOR','2026-12-18 18:30:07'),(1,10,'DONOR','2026-12-19 05:17:30'),(1,11,'RECIPIENT','2026-12-19 05:18:41'),(2,2,'RECIPIENT','2026-12-17 05:53:42'),(2,3,'VOLUNTEER','2026-12-17 05:53:42'),(2,11,'RECIPIENT','2026-12-19 05:19:01');
/*!40000 ALTER TABLE `organization_members` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `organizations`
--

DROP TABLE IF EXISTS `organizations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `organizations` (
  `organization_id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `type` varchar(255) DEFAULT NULL,
  `verification_status` varchar(255) DEFAULT NULL,
  `contact` varchar(255) DEFAULT NULL,
  `service_area` varchar(255) DEFAULT NULL,
  `address` varchar(255) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`organization_id`),
  CONSTRAINT `organizations_chk_1` CHECK ((`verification_status` in (_utf8mb4'PENDING',_utf8mb4'APPROVED',_utf8mb4'REJECTED')))
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `organizations`
--

LOCK TABLES `organizations` WRITE;
/*!40000 ALTER TABLE `organizations` DISABLE KEYS */;
INSERT INTO `organizations` VALUES (1,'Fresh Restaurant','RESTAURANT','APPROVED','9876543210','VijayawadaAuto','Benz Circle, Vijayawada','2026-12-17 05:53:26'),(2,'Helping Hands NGO','NGO','APPROVED','9876543211','Vijayawada','Governorpet, Vijayawada','2026-12-17 05:53:26'),(4,'Helping Hands Foundation','NGO','PENDING','9876543215','Vijayawada','Benz Circle, Vijayawada','2026-12-18 09:22:09');
/*!40000 ALTER TABLE `organizations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `pickups`
--

DROP TABLE IF EXISTS `pickups`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `pickups` (
  `pickup_id` bigint NOT NULL AUTO_INCREMENT,
  `reservation_id` bigint NOT NULL,
  `volunteer_id` bigint DEFAULT NULL,
  `scheduled_at` datetime NOT NULL,
  `collected_at` datetime DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`pickup_id`),
  UNIQUE KEY `reservation_id` (`reservation_id`),
  KEY `idx_pickup_volunteer` (`volunteer_id`),
  CONSTRAINT `pickups_ibfk_1` FOREIGN KEY (`reservation_id`) REFERENCES `reservations` (`reservation_id`),
  CONSTRAINT `pickups_ibfk_2` FOREIGN KEY (`volunteer_id`) REFERENCES `users` (`user_id`),
  CONSTRAINT `pickups_chk_1` CHECK ((`status` in (_utf8mb4'SCHEDULED',_utf8mb4'ASSIGNED',_utf8mb4'IN_PROGRESS',_utf8mb4'COLLECTED',_utf8mb4'CANCELLED')))
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `pickups`
--

LOCK TABLES `pickups` WRITE;
/*!40000 ALTER TABLE `pickups` DISABLE KEYS */;
INSERT INTO `pickups` VALUES (9,9,2,'2026-12-20 11:00:00','2026-12-18 19:47:57','COLLECTED','2026-12-18 06:57:44'),(10,10,2,'2026-12-19 12:00:00',NULL,'SCHEDULED','2026-12-18 06:57:44'),(13,11,1,'2026-12-19 10:00:00',NULL,'SCHEDULED','2026-12-18 08:02:38'),(14,12,1,'2026-12-20 10:00:00','2026-12-18 16:35:47','COLLECTED','2026-12-18 09:07:45');
/*!40000 ALTER TABLE `pickups` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `reservations`
--

DROP TABLE IF EXISTS `reservations`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `reservations` (
  `reservation_id` bigint NOT NULL AUTO_INCREMENT,
  `listing_id` bigint NOT NULL,
  `recipient_org_id` bigint NOT NULL,
  `requested_qty` decimal(10,2) NOT NULL,
  `pickup_slot` datetime DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`reservation_id`),
  KEY `idx_reservation_listing` (`listing_id`),
  KEY `idx_reservation_recipient` (`recipient_org_id`),
  CONSTRAINT `reservations_ibfk_1` FOREIGN KEY (`listing_id`) REFERENCES `food_listings` (`listing_id`),
  CONSTRAINT `reservations_ibfk_2` FOREIGN KEY (`recipient_org_id`) REFERENCES `organizations` (`organization_id`),
  CONSTRAINT `reservations_chk_1` CHECK ((`requested_qty` > 0)),
  CONSTRAINT `reservations_chk_2` CHECK ((`status` in (_utf8mb4'PENDING',_utf8mb4'CONFIRMED',_utf8mb4'CANCELLED',_utf8mb4'REJECTED',_utf8mb4'COMPLETED')))
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `reservations`
--

LOCK TABLES `reservations` WRITE;
/*!40000 ALTER TABLE `reservations` DISABLE KEYS */;
INSERT INTO `reservations` VALUES (9,1,2,12.00,'2026-12-19 10:00:00','PENDING','2026-12-18 06:46:34','2026-12-18 08:54:02'),(10,1,2,3.00,'2026-12-19 11:00:00','CONFIRMED','2026-12-18 06:46:34','2026-12-18 06:46:34'),(11,2,2,4.00,'2026-12-19 12:00:00','PENDING','2026-12-18 06:46:34','2026-12-18 06:46:34'),(12,2,2,2.00,'2026-12-19 14:00:00','CONFIRMED','2026-12-18 06:46:34','2026-12-18 06:46:34'),(13,1,2,1.00,'2026-12-19 16:00:00','CANCELLED','2026-12-18 06:46:34','2026-12-18 06:46:34'),(15,1,2,5.00,'2026-12-19 10:00:00','CONFIRMED','2026-12-18 08:45:45','2026-12-18 10:48:33'),(16,1,2,5.00,'2026-12-20 10:00:00','PENDING','2026-12-18 08:58:45','2026-12-18 08:58:45');
/*!40000 ALTER TABLE `reservations` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `users`
--

DROP TABLE IF EXISTS `users`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `users` (
  `user_id` bigint NOT NULL AUTO_INCREMENT,
  `name` varchar(255) NOT NULL,
  `email` varchar(255) NOT NULL,
  `password` varchar(255) NOT NULL,
  `role` varchar(255) DEFAULT NULL,
  `status` varchar(255) DEFAULT NULL,
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`user_id`),
  UNIQUE KEY `email` (`email`),
  CONSTRAINT `users_chk_1` CHECK ((`role` in (_utf8mb4'DONOR',_utf8mb4'RECIPIENT',_utf8mb4'VOLUNTEER',_utf8mb4'ADMIN'))),
  CONSTRAINT `users_chk_2` CHECK ((`status` in (_utf8mb4'ACTIVE',_utf8mb4'INACTIVE',_utf8mb4'BLOCKED')))
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `users`
--

LOCK TABLES `users` WRITE;
/*!40000 ALTER TABLE `users` DISABLE KEYS */;
INSERT INTO `users` VALUES (1,'Rohit','rohit123@gmail.com','$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy','DONOR','ACTIVE',NULL,'2026-12-18 19:10:11'),(2,'Rahul','rahul@gmail.com','hashed_password_2','RECIPIENT','ACTIVE','2026-12-17 05:53:13','2026-12-17 05:53:13'),(3,'ArjunTendulkar','arjun@gmail.com','hashed_password_3','VOLUNTEER','ACTIVE','2026-12-17 05:53:13','2026-12-18 09:30:06'),(7,'Kiran','kiran@example.com','Test@123','VOLUNTEER','ACTIVE','2026-12-18 09:30:52','2026-12-18 09:30:52'),(8,'Rebel','rebel123@gmail.com','$2a$10$iccQ8.L7sQYdiLEsaO59nOZs4rpXdVXqBohyUcVPc/Lt/WbyHwq0C','DONOR','ACTIVE','2026-12-18 15:02:13','2026-12-18 15:02:13'),(9,'Test User','testuser2026@gmail.com','$2a$10$AmBMes6i40brgswUfMah0OkNh.UYriXxhUfIB8Ey0wiOIl2l4.9FC','DONOR','ACTIVE','2026-12-18 19:01:52','2026-12-18 19:01:52'),(10,'user','user12345@gmail.com','$2a$10$liHrlybquSbToMERZIEBNexNVVEN1v.xXdD8tHF2jQKUqL8Env9D2','DONOR','ACTIVE','2026-12-18 19:12:14','2026-12-18 19:12:14'),(11,'Recipient','recipient@gmail.com','$2a$10$D5NOZikUusSLeyekjTriH.rq5xsbdTjIXo/m5rZ60uXYOMdCo1SWO','RECIPIENT','ACTIVE','2026-12-18 19:34:02','2026-12-18 19:34:02'),(12,'Volunteer','volunteer@gmail.com','$2a$10$r/6rad5rGHyIrNaIq47EpOPX8Tpf5ZgIDrS3rsPELaDr9IDmVN0ni','VOLUNTEER','ACTIVE','2026-12-18 19:35:43','2026-12-18 19:35:43'),(13,'FoodBridge Admin','admin@foodbridge.local','$2a$10$nWC0T7Rh37Fusfr.WOmWKuIZChiPufqd6k.21YOnf/0zJ.2J9xXma','ADMIN','ACTIVE','2026-12-19 05:12:11','2026-12-19 05:12:11');
/*!40000 ALTER TABLE `users` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-19 12:29:59
