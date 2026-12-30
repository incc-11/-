package com.weixin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单表实体类（表名为 order1，避免与关键字 order 冲突）
 */
@Data
@TableName("order1")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    private Double price = 0.0;

    private Double promotion = 0.0;

    /** 支付时使用的用户优惠券 id（user_coupon.id），未使用为 null */
    private Integer userCouponId;

    /** 支付时优惠券抵扣的金额（实付 price = 原价 - couponDiscount） */
    private Double couponDiscount = 0.0;

    private Integer number = 0;

    private Integer isPay = 0;

    /** 订单状态：0 待支付、1 已支付、3 已取消 */
    private Integer status = 0;

    /** 取消时间 */
    private LocalDateTime cancelTime;

    private String comment = "";

    private LocalDateTime createTime;

    private LocalDateTime payTime;
}
