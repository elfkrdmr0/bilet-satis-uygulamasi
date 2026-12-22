CREATE DATABASE IF NOT EXISTS bilet_sistemi CHARACTER SET utf8mb4;
USE bilet_sistemi;
SET NAMES utf8mb4;

DROP TABLE IF EXISTS `ayarlar`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ayarlar` (
  `anahtar` varchar(50) NOT NULL,
  `deger` decimal(10,2) NOT NULL,
  PRIMARY KEY (`anahtar`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ayarlar`
--

LOCK TABLES `ayarlar` WRITE;
/*!40000 ALTER TABLE `ayarlar` DISABLE KEYS */;
INSERT INTO `ayarlar` VALUES ('km_basi_ucret',3.00);
/*!40000 ALTER TABLE `ayarlar` ENABLE KEYS */;
UNLOCK TABLES;

DROP TABLE IF EXISTS `sehirler`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sehirler` (
  `plaka` int NOT NULL,
  `ad` varchar(50) NOT NULL,
  `enlem` double NOT NULL,
  `boylam` double NOT NULL,
  `havalimani_var` tinyint(1) NOT NULL DEFAULT '1',
  `tren_var` tinyint(1) NOT NULL DEFAULT '1',
  PRIMARY KEY (`plaka`),
  UNIQUE KEY `ad` (`ad`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sehirler`
--

LOCK TABLES `sehirler` WRITE;
/*!40000 ALTER TABLE `sehirler` DISABLE KEYS */;
INSERT INTO `sehirler` VALUES (1,'Adana',37,35.32,1,1),(2,'Adıyaman',37.76,38.28,1,1),(3,'Afyonkarahisar',38.76,30.54,0,1),(4,'Ağrı',39.72,43.05,1,0),(5,'Amasya',40.65,35.83,1,1),(6,'Ankara',39.93,32.86,1,1),(7,'Antalya',36.9,30.71,1,0),(8,'Artvin',41.18,41.82,1,0),(9,'Aydın',37.84,27.85,0,1),(10,'Balıkesir',39.65,27.88,1,1),(11,'Bilecik',40.14,29.98,0,1),(12,'Bingöl',38.88,40.5,1,1),(13,'Bitlis',38.4,42.11,0,1),(14,'Bolu',40.73,31.61,0,0),(15,'Burdur',37.72,30.29,0,1),(16,'Bursa',40.19,29.06,1,0),(17,'Çanakkale',40.15,26.41,1,0),(18,'Çankırı',40.6,33.62,0,1),(19,'Çorum',40.55,34.95,0,0),(20,'Denizli',37.77,29.09,1,1),(21,'Diyarbakır',37.91,40.23,1,1),(22,'Edirne',41.68,26.56,0,1),(23,'Elazığ',38.67,39.22,1,1),(24,'Erzincan',39.75,39.49,1,1),(25,'Erzurum',39.9,41.27,1,1),(26,'Eskişehir',39.78,30.52,1,1),(27,'Gaziantep',37.07,37.38,1,1),(28,'Giresun',40.91,38.39,1,0),(29,'Gümüşhane',40.46,39.48,0,0),(30,'Hakkari',37.57,43.74,1,0),(31,'Hatay',36.2,36.16,1,1),(32,'Isparta',37.76,30.55,1,1),(33,'Mersin',36.81,34.64,1,1),(34,'İstanbul',41.01,28.98,1,1),(35,'İzmir',38.42,27.14,1,1),(36,'Kars',40.6,43.1,1,1),(37,'Kastamonu',41.39,33.78,1,0),(38,'Kayseri',38.72,35.48,1,1),(39,'Kırklareli',41.73,27.22,0,1),(40,'Kırşehir',39.15,34.16,0,0),(41,'Kocaeli',40.77,29.94,1,1),(42,'Konya',37.87,32.48,1,1),(43,'Kütahya',39.42,29.98,1,1),(44,'Malatya',38.36,38.31,1,1),(45,'Manisa',38.61,27.43,0,1),(46,'Kahramanmaraş',37.58,36.94,1,1),(47,'Mardin',37.31,40.73,1,0),(48,'Muğla',37.22,28.36,1,0),(49,'Muş',38.74,41.49,1,1),(50,'Nevşehir',38.62,34.71,1,0),(51,'Niğde',37.97,34.68,0,1),(52,'Ordu',40.98,37.88,1,0),(53,'Rize',41.02,40.52,1,0),(54,'Sakarya',40.77,30.4,0,1),(55,'Samsun',41.29,36.33,1,1),(56,'Siirt',37.93,41.94,1,1),(57,'Sinop',42.03,35.15,1,0),(58,'Sivas',39.75,37.01,1,1),(59,'Tekirdağ',40.98,27.51,1,1),(60,'Tokat',40.31,36.55,1,1),(61,'Trabzon',41,39.72,1,0),(62,'Tunceli',39.11,39.55,0,0),(63,'Şanlıurfa',37.16,38.79,1,0),(64,'Uşak',38.68,29.41,0,1),(65,'Van',38.5,43.38,1,1),(66,'Yozgat',39.82,34.81,0,1),(67,'Zonguldak',41.45,31.79,1,1),(68,'Aksaray',38.37,34.03,0,0),(69,'Bayburt',40.26,40.23,0,0),(70,'Karaman',37.18,33.22,0,1),(71,'Kırıkkale',39.85,33.51,0,1),(72,'Batman',37.88,41.13,1,1),(73,'Şırnak',37.52,42.46,1,0),(74,'Bartın',41.64,32.34,0,0),(75,'Ardahan',41.11,42.7,0,0),(76,'Iğdır',39.92,44.04,1,0),(77,'Yalova',40.65,29.27,0,0),(78,'Karabük',41.2,32.63,0,1),(79,'Kilis',36.72,37.12,0,0),(80,'Osmaniye',37.07,36.25,0,1),(81,'Düzce',40.84,31.16,0,0);
/*!40000 ALTER TABLE `sehirler` ENABLE KEYS */;
UNLOCK TABLES;

