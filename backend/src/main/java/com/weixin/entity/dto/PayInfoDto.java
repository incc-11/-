package com.weixin.entity.dto;

import lombok.Data;

import java.util.List;

/**
 * 支付信息 DTO：GET /food/payInfo 的返回值
 * 给前端支付弹层用：订单当前应付金额 + 用户手上未使用的优惠券（带是否可用标记）
 */
@Data
public class PayInfoDto {

    private Integer order_id;

    /** 订单当前应付金额（下单时已扣除满减优惠） */
    private Double price;

    /** 用户未使用且未过期的优惠券列表，可用的排前面、面额大的排前面 */
    private List<PayCouponDto> coupons;
}
