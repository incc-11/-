-- MySQL dump 10.13  Distrib 9.7.4, for Win64 (x86_64)
--
-- Host: 127.0.0.1    Database: weixin
-- ------------------------------------------------------
-- Server version	9.7.4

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
SET @MYSQLDUMP_TEMP_LOG_BIN = @@SESSION.SQL_LOG_BIN;
SET @@SESSION.SQL_LOG_BIN= 0;

--
-- GTID state at the beginning of the backup 
--

SET @@GLOBAL.GTID_PURGED=/*!80000 '+'*/ 'ae570b94-cfb5-11f1-8c25-d4939042658e:1-497';

--
-- Table structure for table `admin`
--

DROP TABLE IF EXISTS `admin`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `admin` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `username` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `password` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `salt` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `username` (`username`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `admin`
--

LOCK TABLES `admin` WRITE;
/*!40000 ALTER TABLE `admin` DISABLE KEYS */;
/*!40000 ALTER TABLE `admin` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `category`
--

DROP TABLE IF EXISTS `category`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `category` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `sort` int NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `category`
--

LOCK TABLES `category` WRITE;
/*!40000 ALTER TABLE `category` DISABLE KEYS */;
INSERT INTO `category` VALUES (1,'热销推荐',1),(2,'特色小吃',2),(3,'甜粥',3),(4,'凉菜',4),(5,'醇香奶茶',5),(6,'主食',6),(7,'小炒菜',7),(8,'现磨咖啡',8),(9,'鲜果奶茶',9);
/*!40000 ALTER TABLE `category` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `food`
--

DROP TABLE IF EXISTS `food`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `food` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `category_id` int unsigned NOT NULL DEFAULT '0',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `price` decimal(10,2) unsigned NOT NULL DEFAULT '0.00',
  `image_url` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `status` tinyint unsigned NOT NULL DEFAULT '0',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime DEFAULT NULL,
  `delete_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=82 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `food`
--

LOCK TABLES `food` WRITE;
/*!40000 ALTER TABLE `food` DISABLE KEYS */;
INSERT INTO `food` VALUES (1,1,'奶香糯玉米松饼',14.00,'images/1.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(2,1,'鲜枣馍',13.00,'images/2.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(3,1,'华夫饼',12.00,'images/3.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(4,1,'琥珀珍珠奶茶（中杯）',10.00,'images/4.webp',1,'2024-04-16 09:22:15',NULL,NULL),(5,1,'香柠咖啡（大杯）',14.00,'images/5.webp',1,'2024-04-16 09:22:15',NULL,NULL),(6,1,'柠檬椰果养乐多/大杯',17.00,'images/6.webp',1,'2024-04-16 09:22:15',NULL,NULL),(7,1,'芒果养乐多/大杯',16.00,'images/7.webp',1,'2024-04-16 09:22:15',NULL,NULL),(8,1,'葡萄柚养乐多/大杯',18.00,'images/8.webp',1,'2024-04-16 09:22:15',NULL,NULL),(9,1,'绿茶养乐多/大杯',14.00,'images/9.webp',1,'2024-04-16 09:22:15',NULL,NULL),(10,1,'加10元得冷饮杯',10.00,'images/10.webp',1,'2024-04-16 09:22:15',NULL,NULL),(11,1,'红茶拿铁/大杯',14.00,'images/11.webp',1,'2024-04-16 09:22:15',NULL,NULL),(12,1,'珍珠红茶拿铁/大杯',14.00,'images/12.webp',1,'2024-04-16 09:22:15',NULL,NULL),(13,1,'鲜醇牛奶三兄弟/中杯',14.00,'images/13.webp',1,'2024-04-16 09:22:15',NULL,NULL),(14,1,'鲜醇草莓欧蕾/中杯',14.00,'images/14.webp',1,'2024-04-16 09:22:15',NULL,NULL),(15,1,'鲜醇芒果欧蕾/中杯',12.00,'images/15.webp',1,'2024-04-16 09:22:15',NULL,NULL),(16,1,'铁观音茶拿铁珍珠/大杯',15.00,'images/16.webp',1,'2024-04-16 09:22:15',NULL,NULL),(17,2,'南瓜荷叶饼',13.00,'images/17.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(18,2,'鲜枣馍',12.00,'images/18.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(19,2,'芝士火腿包',10.00,'images/19.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(20,2,'华夫饼',10.00,'images/20.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(21,3,'红豆薏米紫米粥',15.00,'images/21.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(22,3,'枸杞酒酿玉米羹',14.00,'images/22.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(23,3,'红豆桂圆银耳羹/大份',14.00,'images/23.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(24,3,'红豆桂圆银耳羹/小份',11.00,'images/24.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(25,3,'冬瓜酥肉汤/大份',14.00,'images/25.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(26,3,'冬瓜酥肉汤/小份',11.00,'images/26.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(27,3,'土豆炖豆腐/大份',14.00,'images/27.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(28,3,'土豆炖豆腐/小份',11.00,'images/28.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(29,4,'口水鸡',12.00,'images/29.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(30,5,'鲜芋奶茶/中杯',11.00,'images/30.webp',1,'2024-04-16 09:22:15',NULL,NULL),(31,5,'珍珠奶茶/大杯',11.00,'images/31.webp',1,'2024-04-16 09:22:15',NULL,NULL),(32,5,'珍珠奶茶/中杯',9.00,'images/32.webp',1,'2024-04-16 09:22:15',NULL,NULL),(33,5,'布丁奶茶/大杯',11.00,'images/33.webp',1,'2024-04-16 09:22:15',NULL,NULL),(34,5,'布丁奶茶/中杯',9.00,'images/34.webp',1,'2024-04-16 09:22:15',NULL,NULL),(35,5,'奶茶三兄弟/大杯',13.00,'images/35.webp',1,'2024-04-16 09:22:15',NULL,NULL),(36,5,'奶茶三兄弟/中杯',11.00,'images/36.webp',1,'2024-04-16 09:22:15',NULL,NULL),(37,5,'双拼奶茶/大杯',12.00,'images/37.webp',1,'2024-04-16 09:22:15',NULL,NULL),(38,5,'双拼奶茶/中杯',10.00,'images/38.webp',1,'2024-04-16 09:22:15',NULL,NULL),(39,5,'红豆奶茶/大杯',12.00,'images/39.webp',1,'2024-04-16 09:22:15',NULL,NULL),(40,5,'红豆奶茶/中杯',10.00,'images/40.webp',1,'2024-04-16 09:22:15',NULL,NULL),(41,5,'QQ奶茶/大杯',12.00,'images/41.webp',1,'2024-04-16 09:22:15',NULL,NULL),(42,5,'QQ奶茶/中杯',10.00,'images/42.webp',1,'2024-04-16 09:22:15',NULL,NULL),(43,5,'椰果奶茶/大杯',11.00,'images/43.webp',1,'2024-04-16 09:22:15',NULL,NULL),(44,5,'椰果奶茶/中杯',9.00,'images/44.webp',1,'2024-04-16 09:22:15',NULL,NULL),(45,5,'仙草冻奶茶/大杯',11.00,'images/45.webp',1,'2024-04-16 09:22:15',NULL,NULL),(46,5,'仙草冻奶茶/中杯',9.00,'images/46.webp',1,'2024-04-16 09:22:15',NULL,NULL),(47,5,'铁观音珍珠奶茶/大杯',12.00,'images/47.webp',1,'2024-04-16 09:22:15',NULL,NULL),(48,5,'琥珀珍珠奶茶大杯 ',12.00,'images/48.webp',1,'2024-04-16 09:22:15',NULL,NULL),(49,6,'奶香糯玉米松饼',10.00,'images/49.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(50,6,'红糖酥饼',10.00,'images/50.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(51,7,'耗油青菜小炒/大份',12.00,'images/51.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(52,7,'耗油青菜小炒/小份',10.00,'images/52.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(53,7,'鸡蛋木耳小炒/大份',12.00,'images/53.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(54,7,'鸡蛋木耳小炒/小份',10.00,'images/54.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(55,7,'可乐鸡翅',11.00,'images/55.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(56,7,'油菜沙拉/大份',11.00,'images/56.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(57,7,'油菜沙拉/小份',9.00,'images/57.jpg',1,'2024-04-16 09:22:15',NULL,NULL),(58,8,'美式咖啡/中杯',8.00,'images/58.webp',1,'2024-04-16 09:22:15',NULL,NULL),(59,8,'香柠咖啡/大杯',14.00,'images/59.webp',1,'2024-04-16 09:22:15',NULL,NULL),(60,8,'拿铁咖啡/大杯',16.00,'images/60.webp',1,'2024-04-16 09:22:15',NULL,NULL),(61,8,'拿铁咖啡/中杯',13.00,'images/61.webp',1,'2024-04-16 09:22:15',NULL,NULL),(62,8,'卡布奇诺/大杯',16.00,'images/62.webp',1,'2024-04-16 09:22:15',NULL,NULL),(63,8,'卡布奇诺/中杯',13.00,'images/63.webp',1,'2024-04-16 09:22:15',NULL,NULL),(64,8,'摩卡咖啡/大杯',19.00,'images/64.webp',1,'2024-04-16 09:22:15',NULL,NULL),(65,8,'摩卡咖啡/中杯',16.00,'images/65.webp',1,'2024-04-16 09:22:15',NULL,NULL),(66,8,'珍珠拿铁/大杯',16.00,'images/66.webp',1,'2024-04-16 09:22:15',NULL,NULL),(67,8,'香草拿铁/大杯',19.00,'images/67.webp',1,'2024-04-16 09:22:15',NULL,NULL),(68,8,'香草拿铁/中杯',16.00,'images/68.webp',1,'2024-04-16 09:22:15',NULL,NULL),(69,8,'法式奶霜咖啡/大杯',15.00,'images/69.webp',1,'2024-04-16 09:22:15',NULL,NULL),(70,8,'海盐焦糖拿铁/大杯',18.00,'images/70.webp',1,'2024-04-16 09:22:15',NULL,NULL),(71,8,'海盐焦糖拿铁/中杯',15.00,'images/71.webp',1,'2024-04-16 09:22:15',NULL,NULL),(72,8,'香柠咖啡',14.00,'images/72.webp',1,'2024-04-16 09:22:15',NULL,NULL),(73,9,'法式奶霜草莓果茶（大杯）',15.00,'images/73.webp',1,'2024-04-16 09:22:15',NULL,NULL),(74,9,'鲜百香双响炮/大杯',13.00,'images/74.webp',1,'2024-04-16 09:22:15',NULL,NULL),(75,9,'柠檬霸/大杯',13.00,'images/75.webp',1,'2024-04-16 09:22:15',NULL,NULL),(76,9,'金桔柠檬汁/中杯',11.00,'images/76.webp',1,'2024-04-16 09:22:15',NULL,NULL),(77,9,'葡萄柚绿茶/中杯',11.00,'images/77.webp',1,'2024-04-16 09:22:15',NULL,NULL),(78,9,'草莓果茶/中杯',10.00,'images/78.webp',1,'2024-04-16 09:22:15',NULL,NULL),(79,9,'鲜柠檬红茶/中杯',10.00,'images/79.webp',1,'2024-04-16 09:22:15',NULL,NULL),(80,9,'鲜柠檬绿茶/中杯',10.00,'images/80.webp',1,'2024-04-16 09:22:15',NULL,NULL),(81,9,'鲜百香绿茶/中杯',10.00,'images/81.webp',1,'2024-04-16 09:22:15',NULL,NULL);
/*!40000 ALTER TABLE `food` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order1`
--

DROP TABLE IF EXISTS `order1`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order1` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `user_id` int unsigned NOT NULL DEFAULT '0',
  `price` decimal(10,2) unsigned NOT NULL DEFAULT '0.00',
  `promotion` decimal(10,2) unsigned NOT NULL DEFAULT '0.00',
  `number` int unsigned NOT NULL DEFAULT '0',
  `is_pay` tinyint unsigned NOT NULL DEFAULT '0',
  `is_taken` tinyint unsigned NOT NULL DEFAULT '0',
  `comment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP,
  `pay_time` datetime DEFAULT NULL,
  `taken_time` datetime DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=97 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order1`
--

LOCK TABLES `order1` WRITE;
/*!40000 ALTER TABLE `order1` DISABLE KEYS */;
INSERT INTO `order1` VALUES (29,1,41.00,0.00,3,1,0,'fdsfsddd','2024-04-18 20:43:07','2024-04-18 20:43:13',NULL),(30,1,39.00,0.00,3,1,0,'sdad','2024-04-18 23:13:02','2024-04-18 23:13:06',NULL),(31,1,48.00,0.00,4,1,0,'dfdsfads','2024-04-18 23:13:54','2024-04-18 23:14:01',NULL),(32,1,42.00,0.00,4,1,0,'dsfdsf','2024-04-18 23:14:52','2024-04-18 23:14:56',NULL),(33,1,24.00,0.00,2,1,0,'defwed','2024-04-18 23:15:15','2024-04-18 23:15:19',NULL),(34,1,29.00,0.00,3,1,0,'','2024-04-18 23:15:31','2024-04-18 23:15:34',NULL),(35,1,36.00,0.00,3,1,0,'','2024-04-18 23:15:47','2024-04-18 23:15:50',NULL),(36,1,33.00,0.00,3,1,0,'','2024-04-18 23:15:56','2024-04-18 23:15:59',NULL),(37,1,32.00,0.00,2,1,0,'','2024-04-18 23:16:10','2024-04-18 23:16:12',NULL),(38,1,28.00,0.00,2,1,0,'','2024-04-18 23:16:19','2024-04-18 23:16:21',NULL),(39,1,26.00,0.00,2,1,0,'','2024-04-18 23:16:52','2024-04-18 23:16:54',NULL),(40,1,26.00,0.00,2,0,0,'','2024-04-18 23:16:52',NULL,NULL),(41,1,40.00,0.00,3,0,0,'','2024-04-19 10:10:43',NULL,NULL),(42,1,124.00,0.00,10,1,0,'','2024-04-19 10:35:00','2024-04-19 10:35:40',NULL),(43,1,102.00,0.00,9,0,0,'','2024-04-19 10:36:32',NULL,NULL),(44,1,112.00,0.00,9,0,0,'','2024-04-19 13:15:37',NULL,NULL),(45,1,69.00,0.00,7,0,0,'','2024-04-19 13:18:05',NULL,NULL),(46,1,86.00,0.00,7,0,0,'','2024-04-19 13:31:45',NULL,NULL),(47,1,128.00,0.00,12,1,0,'qqq','2024-04-19 13:45:21','2024-04-19 13:45:33',NULL),(48,1,154.00,0.00,14,0,0,'','2024-04-19 14:56:15',NULL,NULL),(49,1,45.00,0.00,5,1,0,'gdgf','2024-04-19 15:06:51','2024-04-19 15:06:56',NULL),(50,1,36.00,0.00,3,1,0,'444','2024-04-19 15:35:24','2024-04-19 15:35:28',NULL),(51,1,50.00,0.00,4,1,0,'试试','2024-05-07 09:02:37','2024-05-07 09:02:53',NULL),(52,1,60.00,0.00,6,0,0,'','2024-05-10 08:35:59',NULL,NULL),(53,1,28.00,0.00,2,1,0,'','2025-04-24 21:02:55','2025-04-24 21:03:02',NULL),(54,1,70.00,0.00,7,1,0,'','2025-04-25 08:37:42','2025-04-25 08:37:52',NULL),(55,1,14.00,0.00,1,1,0,'','2025-04-25 08:39:34','2025-04-25 08:39:42',NULL),(56,1,44.00,0.00,3,0,0,'','2025-05-14 10:48:55',NULL,NULL),(57,1,31.00,0.00,2,0,0,'','2025-05-15 19:58:16',NULL,NULL),(58,1,56.00,0.00,6,0,0,'','2025-05-15 20:16:35',NULL,NULL),(59,1,38.00,0.00,3,0,0,'','2025-05-15 20:29:16',NULL,NULL),(60,1,48.00,0.00,5,0,0,'','2025-05-15 20:37:19',NULL,NULL),(61,1,22.00,0.00,2,0,0,'','2025-05-15 20:37:35',NULL,NULL),(62,1,49.00,0.00,4,0,0,'','2025-05-15 21:05:08',NULL,NULL),(63,1,34.00,0.00,3,0,0,'','2025-05-15 21:05:50',NULL,NULL),(64,1,46.00,0.00,5,0,0,'','2025-05-15 21:06:39',NULL,NULL),(65,1,26.00,0.00,2,0,0,'','2025-05-15 21:07:38',NULL,NULL),(66,1,44.00,0.00,4,0,0,'','2025-05-15 21:27:09',NULL,NULL),(67,1,50.00,0.00,4,1,0,'','2025-05-15 21:28:35','2025-05-15 21:28:38',NULL),(68,1,34.00,0.00,3,1,0,'','2025-05-15 21:32:41','2025-05-15 21:32:44',NULL),(69,1,34.00,0.00,3,0,0,'','2025-05-16 08:36:40',NULL,NULL),(70,1,50.00,0.00,4,0,0,'','2025-05-16 08:58:17',NULL,NULL),(71,1,51.00,0.00,4,0,0,'','2025-05-16 09:02:53',NULL,NULL),(72,1,27.00,0.00,2,0,0,'','2025-05-16 09:04:47',NULL,NULL),(73,1,23.00,0.00,2,0,0,'','2025-05-16 09:08:12',NULL,NULL),(74,1,44.00,0.00,3,0,0,'','2025-05-16 09:18:11',NULL,NULL),(75,1,120.00,0.00,11,0,0,'','2025-05-16 09:20:29',NULL,NULL),(76,1,76.00,0.00,7,0,0,'','2025-05-16 09:27:27',NULL,NULL),(77,1,50.00,0.00,4,1,0,'ddd','2025-05-16 09:29:17','2025-05-16 09:29:21',NULL),(78,1,50.00,0.00,5,1,0,'gfgfd','2025-05-16 10:27:22','2025-05-16 10:28:39',NULL),(79,1,96.00,0.00,8,0,0,'','2025-05-16 10:38:21',NULL,NULL),(80,1,82.00,0.00,6,0,0,'','2025-05-16 10:44:36',NULL,NULL),(81,1,60.00,0.00,6,0,0,'','2025-05-16 10:52:37',NULL,NULL),(82,1,74.00,0.00,6,0,0,'','2025-05-16 10:53:40',NULL,NULL),(83,1,34.00,0.00,3,1,0,'fdfds','2025-05-16 11:06:35','2025-05-16 11:06:39',NULL),(84,1,60.00,0.00,6,1,0,'dfdfds','2025-05-16 11:10:40','2025-05-16 11:10:44',NULL),(85,1,24.00,0.00,2,0,0,'','2026-05-19 19:14:44',NULL,NULL),(86,1,45.00,0.00,4,1,0,'','2026-05-19 19:17:25','2026-05-19 19:17:28',NULL),(87,1,54.00,0.00,6,1,0,'','2026-05-20 08:41:40','2026-05-20 08:41:47',NULL),(88,1,24.00,0.00,2,1,0,'','2026-05-20 08:44:07','2026-05-20 08:44:10',NULL),(89,1,32.00,0.00,3,1,0,'','2026-05-20 08:45:30','2026-05-20 08:45:33',NULL),(90,1,36.00,0.00,3,0,0,'','2026-05-23 16:53:57',NULL,NULL),(91,1,44.00,0.00,4,1,0,'','2026-05-25 10:06:59','2026-05-25 10:07:02',NULL),(92,2,10.00,0.00,1,0,0,'','2026-12-08 20:55:49',NULL,NULL),(93,2,12.00,0.00,1,0,0,'','2026-12-08 20:56:25',NULL,NULL),(94,2,12.00,0.00,1,0,0,'','2026-12-08 20:57:03',NULL,NULL),(95,2,22.00,0.00,2,1,0,'','2026-12-08 20:59:27','2026-12-08 20:59:31',NULL),(96,2,43.00,0.00,4,0,0,'','2026-12-08 21:12:50',NULL,NULL);
/*!40000 ALTER TABLE `order1` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `order_food`
--

DROP TABLE IF EXISTS `order_food`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `order_food` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `order_id` int unsigned NOT NULL DEFAULT '0',
  `food_id` int unsigned NOT NULL DEFAULT '0',
  `number` int unsigned NOT NULL DEFAULT '0',
  `price` decimal(10,2) NOT NULL DEFAULT '0.00',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=222 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `order_food`
--

LOCK TABLES `order_food` WRITE;
/*!40000 ALTER TABLE `order_food` DISABLE KEYS */;
INSERT INTO `order_food` VALUES (1,6,1,1,14.00),(2,6,3,1,12.00),(3,7,1,1,14.00),(4,7,3,1,12.00),(5,8,1,1,14.00),(6,8,3,1,12.00),(7,9,1,1,14.00),(8,9,3,1,12.00),(9,10,1,1,14.00),(10,10,3,1,12.00),(11,11,1,1,14.00),(12,11,3,1,12.00),(13,12,1,1,14.00),(14,12,3,1,12.00),(15,13,1,1,14.00),(16,13,3,1,12.00),(17,14,1,1,14.00),(18,14,3,1,12.00),(19,15,1,1,14.00),(20,15,3,1,12.00),(21,16,1,1,14.00),(22,16,3,1,12.00),(23,17,1,1,14.00),(24,17,3,2,12.00),(25,18,1,2,14.00),(26,18,2,1,13.00),(27,18,3,1,12.00),(28,19,1,2,14.00),(29,19,2,1,13.00),(30,20,1,2,14.00),(31,20,2,1,13.00),(32,21,1,2,14.00),(33,21,2,1,13.00),(34,22,1,2,14.00),(35,22,2,1,13.00),(36,23,1,1,14.00),(37,23,2,2,13.00),(38,24,1,2,14.00),(39,24,2,1,13.00),(40,25,1,2,14.00),(41,25,2,1,13.00),(42,26,1,2,14.00),(43,26,2,1,13.00),(44,27,1,2,14.00),(45,27,2,1,13.00),(46,28,1,2,14.00),(47,28,2,1,13.00),(48,29,1,2,14.00),(49,29,2,1,13.00),(50,30,1,1,14.00),(51,30,2,1,13.00),(52,30,3,1,12.00),(53,31,2,2,13.00),(54,31,3,1,12.00),(55,31,4,1,10.00),(56,32,1,2,14.00),(57,32,3,2,12.00),(58,33,3,2,12.00),(59,34,32,2,9.00),(60,34,33,1,11.00),(61,35,53,3,12.00),(62,36,77,3,11.00),(63,37,65,2,16.00),(64,38,1,2,14.00),(65,39,2,2,13.00),(66,40,2,2,13.00),(67,41,1,2,14.00),(68,41,3,1,12.00),(69,42,1,2,14.00),(70,42,2,2,13.00),(71,42,3,2,12.00),(72,42,4,2,10.00),(73,42,8,2,18.00),(74,43,1,2,14.00),(75,43,2,2,13.00),(76,43,4,2,10.00),(77,43,10,1,10.00),(78,43,11,2,14.00),(79,44,1,2,14.00),(80,44,2,3,13.00),(81,44,3,1,12.00),(82,44,80,1,10.00),(83,44,67,1,19.00),(84,44,12,1,14.00),(85,45,1,2,14.00),(86,45,4,3,10.00),(87,45,34,1,9.00),(88,45,15,1,12.00),(89,46,1,2,14.00),(90,46,3,1,12.00),(91,46,6,1,17.00),(92,46,36,1,11.00),(93,46,14,2,14.00),(94,47,1,2,14.00),(95,47,2,1,13.00),(96,47,75,2,13.00),(97,47,20,2,10.00),(98,47,56,1,11.00),(99,47,80,2,10.00),(100,47,38,2,10.00),(101,48,1,2,14.00),(102,48,2,1,13.00),(103,48,17,1,13.00),(104,48,29,2,12.00),(105,48,37,2,12.00),(106,48,58,2,8.00),(107,48,63,2,13.00),(108,48,80,1,10.00),(109,48,81,1,10.00),(110,49,28,3,11.00),(111,49,31,2,11.00),(112,50,2,2,13.00),(113,50,4,1,10.00),(114,51,7,1,16.00),(115,51,9,1,14.00),(116,51,10,2,10.00),(117,52,2,2,13.00),(118,52,3,2,12.00),(119,52,4,2,10.00),(120,53,1,2,14.00),(121,54,51,3,12.00),(122,54,76,4,11.00),(123,55,9,1,14.00),(124,56,8,3,18.00),(125,57,5,1,14.00),(126,57,6,1,17.00),(127,58,2,1,13.00),(128,58,10,1,10.00),(129,58,20,1,10.00),(130,58,28,1,11.00),(131,58,30,2,11.00),(132,59,3,2,12.00),(133,59,5,1,14.00),(134,60,3,4,12.00),(135,60,4,1,10.00),(136,61,3,1,12.00),(137,61,4,1,10.00),(138,62,5,3,14.00),(139,62,6,1,17.00),(140,63,4,2,10.00),(141,63,5,1,14.00),(142,64,3,3,12.00),(143,64,4,2,10.00),(144,65,2,2,13.00),(145,66,3,2,12.00),(146,66,4,2,10.00),(147,67,2,2,13.00),(148,67,3,2,12.00),(149,68,4,2,10.00),(150,68,5,1,14.00),(151,69,3,2,12.00),(152,69,4,1,10.00),(153,70,2,2,13.00),(154,70,3,1,12.00),(155,70,15,1,12.00),(156,71,5,2,14.00),(157,71,6,1,17.00),(158,71,7,1,16.00),(159,72,4,1,10.00),(160,72,6,1,17.00),(161,73,2,1,13.00),(162,73,4,1,10.00),(163,74,3,1,12.00),(164,74,5,1,14.00),(165,74,8,1,18.00),(166,75,3,2,12.00),(167,75,4,1,10.00),(168,75,16,2,15.00),(169,75,27,2,14.00),(170,75,38,2,10.00),(171,75,46,2,9.00),(172,76,2,2,13.00),(173,76,3,1,12.00),(174,76,4,2,10.00),(175,76,5,2,14.00),(176,77,2,2,13.00),(177,77,3,2,12.00),(178,78,3,1,12.00),(179,78,4,2,10.00),(180,78,5,2,14.00),(181,79,3,2,12.00),(182,79,4,2,10.00),(183,79,5,2,14.00),(184,79,6,2,17.00),(185,80,3,1,12.00),(186,80,4,1,10.00),(187,80,6,2,17.00),(188,80,8,2,18.00),(189,81,2,2,13.00),(190,81,3,2,12.00),(191,81,4,2,10.00),(192,82,3,2,12.00),(193,82,5,2,14.00),(194,82,7,2,16.00),(195,83,4,2,10.00),(196,83,5,1,14.00),(197,84,2,2,13.00),(198,84,3,2,12.00),(199,84,4,2,10.00),(200,85,4,1,10.00),(201,85,5,1,14.00),(202,86,1,3,14.00),(203,86,2,1,13.00),(204,87,3,2,12.00),(205,87,4,4,10.00),(206,88,3,2,12.00),(207,89,3,1,12.00),(208,89,4,2,10.00),(209,90,47,2,12.00),(210,90,48,1,12.00),(211,91,3,2,12.00),(212,91,4,2,10.00),(213,92,4,1,10.00),(214,93,3,1,12.00),(215,94,3,1,12.00),(216,95,3,1,12.00),(217,95,4,1,10.00),(218,96,6,1,17.00),(219,96,21,1,15.00),(220,96,29,1,12.00),(221,96,32,1,9.00);
/*!40000 ALTER TABLE `order_food` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `setting`
--

DROP TABLE IF EXISTS `setting`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `setting` (
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  PRIMARY KEY (`name`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `setting`
--

LOCK TABLES `setting` WRITE;
/*!40000 ALTER TABLE `setting` DISABLE KEYS */;
INSERT INTO `setting` VALUES ('appid','wx2342254e57202754'),('appsecret','YOUR_APPSECRET'),('img_ad','/static/uploads/default/image_ad.png'),('img_category','[\"/static/uploads/default/bottom_1.png\",\"/static/uploads/default/bottom_2.png\",\"/static/uploads/default/bottom_3.png\",\"/static/uploads/default/bottom_1.png\"]'),('img_swiper','[\"/static/uploads/default/banner_1.png\",\"/static/uploads/default/banner_2.png\",\"/static/uploads/default/banner_3.png\"]'),('promotion','[{\"k\":50,\"v\":10}]');
/*!40000 ALTER TABLE `setting` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` int unsigned NOT NULL AUTO_INCREMENT,
  `openid` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL DEFAULT '',
  `price` decimal(10,2) unsigned NOT NULL DEFAULT '0.00',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci ROW_FORMAT=DYNAMIC;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (1,'oyCer65WNi4CgpK_rUjIyAwMEIwM',1566.00,'2024-04-17 21:57:34'),(2,'oKWgFxj3ZD7Za5o8cPqOwThZeBDc',22.00,'2026-12-02 16:44:38');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;
SET @@SESSION.SQL_LOG_BIN = @MYSQLDUMP_TEMP_LOG_BIN;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-12-28  9:58:02
