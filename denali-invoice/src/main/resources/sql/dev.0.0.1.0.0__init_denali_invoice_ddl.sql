CREATE DATABASE `denali_invoice` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */;


CREATE TABLE `denali_invoice`.`access_key` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `access_key` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `service_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(1) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


CREATE TABLE `denali_invoice`.`invoice_check_record` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `success` tinyint(4) NOT NULL,
  `data` json NOT NULL,
  `check_time` datetime NOT NULL,
  `service_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `id_success` (`success`)
) ENGINE=InnoDB AUTO_INCREMENT=21 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;


