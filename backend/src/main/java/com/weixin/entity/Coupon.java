package com.weixin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;

/**
 * 优惠券模板表实体类
 */
@Data
@TableName("coupon")
public class Coupon implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String name;

    /** 兑换所需积分 */
    private Integer costPoints;

    /** 券面额 */
    private Double discountAmount;

    /** 使用门槛 */
    private Double minAmount;

    /** 兑换后有效天数 */
    private Integer validDays;

    /** 1 上架、0 下架 */
    private Integer status;
}
