package com.weixin.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 支付时可选的优惠券 DTO（支付时优惠券选择弹层使用）
 * 一条记录对应“我的优惠券”里的一张 user_coupon
 */
@Data
public class PayCouponDto {

    /** user_coupon 表主键（支付时传给后端的 userCouponId） */
    private Integer id;

    private String name;

    /** 券面额 */
    private Double discount_amount;

    /** 使用门槛（订单金额满多少元可用） */
    private Double min_amount;

    /** 有效期截止时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expire_time;

    /** 当前这笔订单是否可以使用：订单金额 >= 使用门槛 */
    private Boolean usable;

    /** 不可用时的提示文字，如“满30元可用”；可用时为空 */
    private String reason;
}
