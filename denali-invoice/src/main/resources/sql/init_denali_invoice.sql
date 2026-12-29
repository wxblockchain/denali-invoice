CREATE DATABASE IF NOT EXISTS `denali_invoice` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE `denali_invoice`;

CREATE TABLE IF NOT EXISTS `access_key` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `access_key` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `service_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(1) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `invoice_check_record` (
  `id` int(11) NOT NULL AUTO_INCREMENT,
  `success` tinyint(4) NOT NULL,
  `data` json NOT NULL,
  `check_time` varchar(19) NOT NULL,
  `service_name` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `billable` tinyint NULL,
  `invoice_code` varchar(12) NULL,
  `invoice_number` varchar(40) NULL,
  `billing_date` varchar(10) NULL,
  PRIMARY KEY (`id`),
  KEY `id_success` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS `persistent_logins` (
  `username` varchar(64) NOT NULL,
  `series` varchar(64) NOT NULL PRIMARY KEY,
  `token` varchar(64) NOT NULL,
  `last_used` timestamp NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `ocr_record` (
  `id` bigint NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `status` tinyint NOT NULL DEFAULT 1 COMMENT '状态0-删除,1-正在处理,2-识别成功,3-识别失败',
  `invoice_data` text,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
