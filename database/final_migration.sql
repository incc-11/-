-- ============================================================
-- 微信小程序期末大作业 数据库升级脚本（在 Navicat 的 weixin 库中执行）
-- 作用：修改 user、order1，新建 favorite、point_record、coupon、user_coupon，
--       预置优惠券与热门搜索词，并回填历史订单状态。
-- 执行前建议先备份：weixin_backup_before_final.sql 即为升级前的备份。
-- ============================================================

SET NAMES utf8mb4;

-- ------------------------------------------------------------
-- 1. 修改现有表：user 增加昵称、头像、积分
-- ------------------------------------------------------------
ALTER TABLE `user`
  ADD COLUMN `nickname` varchar(64) NOT NULL DEFAULT '' COMMENT '用户昵称' AFTER `openid`,
  ADD COLUMN `avatar` varchar(255) NOT NULL DEFAULT '' COMMENT '头像相对路径' AFTER `nickname`,
  ADD COLUMN `points` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '当前可用积分' AFTER `price`;

-- ------------------------------------------------------------
-- 2. 修改现有表：order1 增加订单状态、取消时间
--    status：0 待支付、1 已支付、2 已完成、3 已取消
-- ------------------------------------------------------------
ALTER TABLE `order1`
  ADD COLUMN `status` tinyint UNSIGNED NOT NULL DEFAULT 0 COMMENT '0待支付 1已支付 2已完成 3已取消' AFTER `is_taken`,
  ADD COLUMN `cancel_time` datetime NULL DEFAULT NULL COMMENT '取消时间' AFTER `status`;

-- ------------------------------------------------------------
-- 3. 新建表：favorite 菜品收藏
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `favorite` (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` int UNSIGNED NOT NULL DEFAULT 0,
  `food_id` int UNSIGNED NOT NULL DEFAULT 0,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_food`(`user_id` ASC, `food_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC COMMENT = '菜品收藏';

-- ------------------------------------------------------------
-- 4. 新建表：point_record 积分流水（正数为获得，负数为消耗）
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `point_record` (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` int UNSIGNED NOT NULL DEFAULT 0,
  `points` int NOT NULL DEFAULT 0 COMMENT '正数获得，负数消耗',
  `type` varchar(20) NOT NULL DEFAULT '' COMMENT 'pay支付获得 / exchange兑换消耗',
  `remark` varchar(255) NOT NULL DEFAULT '',
  `order_id` int UNSIGNED NULL DEFAULT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC COMMENT = '积分流水';

-- ------------------------------------------------------------
-- 5. 新建表：coupon 优惠券模板
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `coupon` (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` varchar(64) NOT NULL DEFAULT '',
  `cost_points` int UNSIGNED NOT NULL DEFAULT 0 COMMENT '兑换所需积分',
  `discount_amount` decimal(10, 2) UNSIGNED NOT NULL DEFAULT 0.00 COMMENT '券面额',
  `min_amount` decimal(10, 2) UNSIGNED NOT NULL DEFAULT 0.00 COMMENT '使用门槛',
  `valid_days` int UNSIGNED NOT NULL DEFAULT 30 COMMENT '兑换后有效天数',
  `status` tinyint UNSIGNED NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC COMMENT = '优惠券模板';

-- ------------------------------------------------------------
-- 6. 新建表：user_coupon 用户兑换得到的优惠券
--    status：0 未使用、1 已使用、2 已过期
-- ------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `user_coupon` (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `user_id` int UNSIGNED NOT NULL DEFAULT 0,
  `coupon_id` int UNSIGNED NOT NULL DEFAULT 0,
  `status` tinyint UNSIGNED NOT NULL DEFAULT 0 COMMENT '0未使用 1已使用 2已过期',
  `exchange_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `expire_time` datetime NULL DEFAULT NULL,
  `use_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = DYNAMIC COMMENT = '用户优惠券';

-- ------------------------------------------------------------
-- 7. 预置优惠券：100 积分兑 5 元券（满 30 元可用）；1000 积分兑 50 元券（满 100 元可用）
--    使用 not exists 避免重复执行时插入重复数据
-- ------------------------------------------------------------
INSERT INTO `coupon` (`name`, `cost_points`, `discount_amount`, `min_amount`, `valid_days`, `status`)
SELECT '5元优惠券', 100, 5.00, 30.00, 30, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `coupon` WHERE `name` = '5元优惠券');

INSERT INTO `coupon` (`name`, `cost_points`, `discount_amount`, `min_amount`, `valid_days`, `status`)
SELECT '50元优惠券', 1000, 50.00, 100.00, 30, 1 FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `coupon` WHERE `name` = '50元优惠券');

-- ------------------------------------------------------------
-- 8. 预置热门搜索词（复用 setting 表的键值结构）
-- ------------------------------------------------------------
INSERT INTO `setting` (`name`, `value`)
VALUES ('hot_search', '["奶茶","咖啡","小炒","粥","松饼","养乐多"]')
ON DUPLICATE KEY UPDATE `value` = VALUES(`value`);

-- ------------------------------------------------------------
-- 9. 回填历史订单状态（is_taken=1 -> 2 已完成；is_pay=1 -> 1 已支付；否则 0 待支付）
--    只回填仍为默认 0 且不是新产生取消单的记录，重复执行结果一致
-- ------------------------------------------------------------
UPDATE `order1`
SET `status` = CASE
  WHEN `is_taken` = 1 THEN 2
  WHEN `is_pay` = 1 THEN 1
  ELSE 0
END
WHERE `status` = 0;

-- ------------------------------------------------------------
-- 10. 检查结果
-- ------------------------------------------------------------
SELECT `id`, `openid`, `nickname`, `avatar`, `price`, `points` FROM `user`;
SELECT `id`, `is_pay`, `is_taken`, `status`, `cancel_time` FROM `order1` ORDER BY `id` DESC LIMIT 10;
SELECT * FROM `coupon`;
SELECT * FROM `setting` WHERE `name` = 'hot_search';
