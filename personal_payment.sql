/*
 Navicat Premium Dump SQL

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 90300 (9.3.0)
 Source Host           : 127.0.0.1:3306
 Source Schema         : personal_payment

 Target Server Type    : MySQL
 Target Server Version : 90300 (9.3.0)
 File Encoding         : 65001

 Date: 22/04/2026 22:43:40
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for card_keys
-- ----------------------------
DROP TABLE IF EXISTS `card_keys`;
CREATE TABLE `card_keys` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `card_key` text COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` datetime(6) NOT NULL,
  `order_id` bigint DEFAULT NULL,
  `product_id` bigint NOT NULL,
  `status` int NOT NULL,
  `used_at` datetime(6) DEFAULT NULL,
  `merchant_id` bigint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- Records of card_keys
-- ----------------------------
BEGIN;
INSERT INTO `card_keys` (`id`, `card_key`, `created_at`, `order_id`, `product_id`, `status`, `used_at`, `merchant_id`) VALUES (1, '1111|12121', '2026-04-22 14:36:13.235239', 1, 1, 1, '2026-04-22 14:36:18.514204', 1);
COMMIT;

-- ----------------------------
-- Table structure for merchants
-- ----------------------------
DROP TABLE IF EXISTS `merchants`;
CREATE TABLE `merchants` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `enabled` int NOT NULL,
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `app_id` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '开放平台 App ID',
  `app_secret` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '开放平台 App Secret（明文存储，传输加密）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `username` (`username`),
  UNIQUE KEY `app_id` (`app_id`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- Records of merchants
-- ----------------------------
BEGIN;
INSERT INTO `merchants` (`id`, `username`, `password`, `name`, `enabled`, `created_at`, `updated_at`, `app_id`, `app_secret`) VALUES (1, 'admin', '$2a$10$x80JuSI9d5HfZb7G0bMDw.nA4usvBh6gnL5neFs/fk9MnpBWtZl8C', '默认商户', 1, '2026-04-22 14:46:14', '2026-04-22 16:39:55', 'APPDD31B11D9B7C47EA', '2f81a8377ac743e7b08027852fb3b891');
INSERT INTO `merchants` (`id`, `username`, `password`, `name`, `enabled`, `created_at`, `updated_at`, `app_id`, `app_secret`) VALUES (3, 'shop1', '$2a$10$3gRTl9Dz04ir8yRgKnG2L.RkGFNlIiNrqhmq0pX4AxXQUwdcXeaua', '测试商户1', 1, '2026-04-22 14:57:23', '2026-04-22 16:54:29', 'APPBE358B6025934848', '6a1ca4b181844260b70b4c33e34e6b65');
INSERT INTO `merchants` (`id`, `username`, `password`, `name`, `enabled`, `created_at`, `updated_at`, `app_id`, `app_secret`) VALUES (4, 'testmerchant', '$2a$10$qyjdMWpgOIhvcNkhJ4xuhu3KLlv05VzDuKTbCCPwUKpJIiHRvo6AK', '测试商户', 1, '2026-04-22 15:29:52', '2026-04-22 15:29:52', NULL, NULL);
COMMIT;

-- ----------------------------
-- Table structure for notify_configs
-- ----------------------------
DROP TABLE IF EXISTS `notify_configs`;
CREATE TABLE `notify_configs` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `merchant_id` bigint NOT NULL,
  `channel` varchar(20) NOT NULL COMMENT 'feishu | telegram',
  `enabled` int NOT NULL,
  `config_json` text NOT NULL COMMENT 'JSON格式的渠道配置',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_merchant_channel` (`merchant_id`,`channel`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='商户通知渠道配置';

-- ----------------------------
-- Records of notify_configs
-- ----------------------------
BEGIN;
INSERT INTO `notify_configs` (`id`, `merchant_id`, `channel`, `enabled`, `config_json`, `created_at`, `updated_at`) VALUES (1, 3, 'feishu', 1, '{\"receiveId\":\"ou_d3eef886a3ae4242e909b12e77317573\",\"appSecret\":\"uTbaElgvX6X4V4DmxdK7CcCdSXMoRFIZ\",\"appId\":\"cli_a90634a49b785cda\"}', '2026-04-22 16:02:07', '2026-04-22 16:27:28');
COMMIT;

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `buyer_contact` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '买家联系方式（开放 API 可为空）',
  `buyer_remark` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `confirmed_at` datetime(6) DEFAULT NULL,
  `created_at` datetime(6) NOT NULL,
  `delivered_at` datetime(6) DEFAULT NULL,
  `delivery_content` text COLLATE utf8mb4_unicode_ci,
  `expired_at` datetime(6) NOT NULL,
  `notify_message_id` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `order_no` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `origin_amount` decimal(10,2) NOT NULL,
  `pay_amount` decimal(10,2) NOT NULL,
  `pay_type` int NOT NULL,
  `product_id` bigint DEFAULT NULL COMMENT '关联商品 ID（开放 API 下单时为 NULL）',
  `status` int NOT NULL,
  `merchant_id` bigint NOT NULL DEFAULT '1',
  `out_trade_no` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '商户侧订单号（开放 API 传入）',
  `notify_url` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '异步回调地址（开放 API 传入）',
  `source` int NOT NULL,
  `subject` varchar(200) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '订单标题（开放 API 传入）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `UK_g8pohnngqi5x1nask7nff2u7w` (`order_no`),
  KEY `idx_out_trade_no` (`out_trade_no`)
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- Records of orders
-- ----------------------------
BEGIN;
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (1, 'hani199012@gmail.com', 'ssss', '2026-04-22 14:36:18.516532', '2026-04-22 14:34:03.005200', '2026-04-22 14:36:18.516548', '1111|12121', '2026-04-22 14:49:03.002811', NULL, '20260422143403601272', 9.90, 9.91, 2, 1, 2, 1, NULL, NULL, 0, NULL);
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (2, '1111@aa.com', '', '2026-04-22 16:11:59.868717', '2026-04-22 16:10:47.698111', '2026-04-22 16:11:59.868730', '\"', '2026-04-22 16:25:47.696926', NULL, '20260422161047750508', 0.01, 0.02, 2, 2, 2, 3, NULL, NULL, 0, NULL);
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (3, '1111@q.com', '', '2026-04-22 16:22:50.465922', '2026-04-22 16:14:04.715315', '2026-04-22 16:22:50.465937', '\"', '2026-04-22 16:29:04.714416', NULL, '20260422161404960292', 0.01, 0.02, 2, 2, 2, 3, NULL, NULL, 0, NULL);
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (4, 'test@test.com', '测试备注', NULL, '2026-04-22 16:20:32.279834', NULL, NULL, '2026-04-22 16:35:32.276355', NULL, '20260422162032847181', 9.90, 9.91, 2, 1, 1, 1, NULL, NULL, 0, NULL);
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (5, '1111@aa.com', '', '2026-04-22 16:28:25.418152', '2026-04-22 16:22:32.996804', '2026-04-22 16:28:25.418171', '\"', '2026-04-22 16:37:32.996288', NULL, '20260422162232430799', 0.01, 0.03, 1, 2, 2, 3, NULL, NULL, 0, NULL);
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (6, 'test@test.com', '', NULL, '2026-04-22 16:24:25.163929', NULL, NULL, '2026-04-22 16:39:25.160221', NULL, '20260422162425246239', 9.90, 9.92, 1, 1, 3, 1, NULL, NULL, 0, NULL);
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (7, 'test@test.com', '', NULL, '2026-04-22 16:25:45.263541', NULL, NULL, '2026-04-22 16:40:45.260396', NULL, '20260422162545895963', 9.90, 9.93, 1, 1, 3, 1, NULL, NULL, 0, NULL);
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (8, '1111@aa.com', '', '2026-04-22 16:28:32.971812', '2026-04-22 16:26:52.945105', '2026-04-22 16:28:32.971826', '\"', '2026-04-22 16:41:52.944610', NULL, '20260422162652723659', 0.01, 0.02, 1, 2, 2, 3, NULL, NULL, 0, NULL);
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (9, '1111@aa.com', '', '2026-04-22 16:28:27.463932', '2026-04-22 16:27:45.474141', '2026-04-22 16:28:27.463950', '\"', '2026-04-22 16:42:45.473666', 'om_x100b51bc26acd8acc42fd47e984f4bf', '20260422162745564127', 0.01, 0.04, 1, 2, 2, 3, NULL, NULL, 0, NULL);
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (10, 'buyer@test.com', NULL, NULL, '2026-04-22 16:40:10.480849', NULL, NULL, '2026-04-22 16:55:10.480445', NULL, '20260422164010860613', 9.90, 9.92, 1, NULL, 3, 1, 'TEST_54267270', 'https://httpbin.org/post', 1, 'VIP会员 30天');
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (11, '', NULL, NULL, '2026-04-22 17:03:16.887475', NULL, NULL, '2026-04-22 17:18:16.885131', NULL, '20260422170316273574', 10.00, 10.01, 1, NULL, 3, 3, 'TEST20260422001', 'https://example.com/notify', 1, '测试商品');
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (12, '', NULL, '2026-04-22 19:34:25.626822', '2026-04-22 19:19:43.353986', '2026-04-22 19:34:25.626835', '', '2026-04-22 19:34:43.350719', NULL, '20260422191943795090', 98.00, 98.01, 1, NULL, 2, 3, 'ORDER_001', 'https://example.com/notify', 1, '年度VIP');
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (13, '', NULL, '2026-04-22 19:34:29.814713', '2026-04-22 19:27:03.435155', '2026-04-22 19:34:29.814730', '', '2026-04-22 19:42:03.431715', NULL, '20260422192703623825', 98.00, 98.02, 1, NULL, 2, 3, 'ORDER_002', 'https://example.com/notify', 1, '年度VIP');
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (14, '', NULL, '2026-04-22 19:34:15.691699', '2026-04-22 19:29:31.903828', '2026-04-22 19:34:15.691708', '', '2026-04-22 19:44:31.900297', 'om_x100b51bf5c638d00c4311a879688954', '20260422192931595035', 98.00, 98.03, 1, NULL, 2, 3, 'ORDER_003', 'https://example.com/notify', 1, '年度VIP');
INSERT INTO `orders` (`id`, `buyer_contact`, `buyer_remark`, `confirmed_at`, `created_at`, `delivered_at`, `delivery_content`, `expired_at`, `notify_message_id`, `order_no`, `origin_amount`, `pay_amount`, `pay_type`, `product_id`, `status`, `merchant_id`, `out_trade_no`, `notify_url`, `source`, `subject`) VALUES (15, '', NULL, NULL, '2026-04-22 19:40:34.683120', NULL, NULL, '2026-04-22 19:55:34.680820', NULL, '20260422194034374023', 98.00, 98.01, 1, NULL, 3, 3, 'ORDER_004', 'https://example.com/notify', 1, '年度VIP');
COMMIT;

-- ----------------------------
-- Table structure for payment_codes
-- ----------------------------
DROP TABLE IF EXISTS `payment_codes`;
CREATE TABLE `payment_codes` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `enabled` int NOT NULL,
  `image_url` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `pay_type` int NOT NULL,
  `qr_content` varchar(500) COLLATE utf8mb4_unicode_ci NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `merchant_id` bigint NOT NULL DEFAULT '1',
  `weight` int NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- Records of payment_codes
-- ----------------------------
BEGIN;
INSERT INTO `payment_codes` (`id`, `enabled`, `image_url`, `pay_type`, `qr_content`, `updated_at`, `merchant_id`, `weight`) VALUES (1, 1, 'http://localhost:8080/uploads/payment-codes/4b7fc7c8bb164e38ad070b31bc3bd919.jpg', 1, 'wxp://f2f0an_hOV03yT31OVaBlDqZiDLcBAcPB4zcy4BJCYABN2I', '2026-04-22 15:45:08.900326', 1, 3);
INSERT INTO `payment_codes` (`id`, `enabled`, `image_url`, `pay_type`, `qr_content`, `updated_at`, `merchant_id`, `weight`) VALUES (2, 1, 'http://localhost:8080/uploads/payment-codes/d1d95a44d6794f2e8caa948d964af642.jpg', 2, 'https://qr.alipay.com/fkx14687rjwgotub59sju23', '2026-04-22 14:29:03.638778', 1, 1);
INSERT INTO `payment_codes` (`id`, `enabled`, `image_url`, `pay_type`, `qr_content`, `updated_at`, `merchant_id`, `weight`) VALUES (3, 1, 'http://localhost:8080/uploads/payment-codes/d8ad94b3194d407e932241ba4aac0347.jpg', 1, 'wxp://f2f0an_hOV03yT31OVaBlDqZiDLcBAcPB4zcy4BJCYABN2I', '2026-04-22 15:45:57.703434', 3, 1);
INSERT INTO `payment_codes` (`id`, `enabled`, `image_url`, `pay_type`, `qr_content`, `updated_at`, `merchant_id`, `weight`) VALUES (4, 1, 'http://localhost:8080/uploads/payment-codes/5af7e0717a8b4689a1391121b656b438.jpg', 2, 'https://qr.alipay.com/fkx14687rjwgotub59sju23', '2026-04-22 15:46:20.106226', 3, 1);
INSERT INTO `payment_codes` (`id`, `enabled`, `image_url`, `pay_type`, `qr_content`, `updated_at`, `merchant_id`, `weight`) VALUES (6, 1, 'http://localhost:8080/uploads/payment-codes/de915ac7c2044157914fd09607bc60b6.jpg', 1, 'wxp://f2f0an_hOV03yT31OVaBlDqZiDLcBAcPB4zcy4BJCYABN2I', '2026-04-22 19:52:17.216432', 3, 3);
COMMIT;

-- ----------------------------
-- Table structure for products
-- ----------------------------
DROP TABLE IF EXISTS `products`;
CREATE TABLE `products` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `created_at` datetime(6) NOT NULL,
  `delivery_config` json DEFAULT NULL,
  `delivery_type` int NOT NULL,
  `description` text COLLATE utf8mb4_unicode_ci,
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `price` decimal(10,2) NOT NULL,
  `sort_order` int DEFAULT NULL,
  `status` int NOT NULL,
  `updated_at` datetime(6) DEFAULT NULL,
  `merchant_id` bigint NOT NULL DEFAULT '1',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------
-- Records of products
-- ----------------------------
BEGIN;
INSERT INTO `products` (`id`, `created_at`, `delivery_config`, `delivery_type`, `description`, `name`, `price`, `sort_order`, `status`, `updated_at`, `merchant_id`) VALUES (1, '2026-04-22 14:32:49.872058', NULL, 1, 'test', 'test', 9.90, 0, 1, '2026-04-22 14:32:49.872083', 1);
INSERT INTO `products` (`id`, `created_at`, `delivery_config`, `delivery_type`, `description`, `name`, `price`, `sort_order`, `status`, `updated_at`, `merchant_id`) VALUES (2, '2026-04-22 15:44:51.187749', '{\"content\": \"\"}', 2, '', 'test', 0.01, 0, 1, '2026-04-22 16:10:25.187393', 3);
COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
