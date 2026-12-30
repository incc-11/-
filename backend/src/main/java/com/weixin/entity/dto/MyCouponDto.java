package com.weixin.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 我的优惠券 DTO（用户已兑换的优惠券，会员中心“我的优惠券”页使用）
 */
@Data
public class MyCouponDto {

    /** user_coupon 表主键 */
    private Integer id;

    private Integer coupon_id;

    private String name;

    /** 券面额 */
    private Double discount_amount;

    /** 使用门槛 */
    private Double min_amount;

    /** 0 未使用、1 已使用、2 已过期 */
    private Integer status;

    private String status_text;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime exchange_time;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime expire_time;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime use_time;
}
