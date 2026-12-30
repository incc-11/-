-- ============================================================
-- 期末大作业增量脚本：支付时使用优惠券
-- 在 final_migration.sql 执行之后运行；如果使用的是已经升级过的 weixin 库，
-- 只需执行本文件即可。
-- 作用：order1 表增加两个字段，记录订单使用了哪张用户优惠券、抵扣了多少钱。
-- 优惠券本身的状态流转仍由 user_coupon 表维护：
--   0 未使用 -> 支付时核销 -> 1 已使用（同时写入 use_time）
-- ============================================================

ALTER TABLE `order1`
  ADD COLUMN `user_coupon_id` INT UNSIGNED NULL DEFAULT NULL COMMENT '使用的用户优惠券ID（user_coupon.id）' AFTER `promotion`,
  ADD COLUMN `coupon_discount` DECIMAL(10,2) UNSIGNED NOT NULL DEFAULT 0.00 COMMENT '优惠券抵扣金额' AFTER `user_coupon_id`;

-- 历史订单没有用过优惠券，字段保持默认值（NULL / 0.00）即可，无需回填。
