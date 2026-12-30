package com.weixin.bean;

import com.weixin.entity.dto.FoodDto;
import lombok.Data;

import java.util.List;

/**
 * 接收前端传过来的数据的参数类（与老师 food1 参考一致）
 */
@Data
public class Param {

    private Integer orderId;

    /** 微信登录临时凭证 code */
    private String code;

    private String token;

    /** 微信登录临时凭证（老师参考使用 js_code） */
    private String js_code;

    /** 下单的菜品列表 */
    private List<FoodDto> order;

    private Integer id;

    private String comment;

    private Integer last_id;

    private Integer row;

    // ================= 期末大作业扩展字段 =================

    /** 收藏/取消收藏的菜品 id */
    private Integer foodId;

    /** 订单状态筛选：null 或小于 0 表示全部 */
    private Integer status;

    /** 兑换的优惠券 id（会员中心积分兑换接口使用，对应 coupon 表） */
    private Integer couponId;

    /** 支付时选择使用的用户优惠券 id（对应 user_coupon 表，0 或不传表示不使用优惠券） */
    private Integer userCouponId;

    /** 用户昵称 */
    private String nickname;

    /** 头像相对路径 */
    private String avatar;

    /** 搜索关键字 */
    private String keyword;

    /** 分类 id，0 或空表示全部 */
    private Integer categoryId;

    /** 排序方式：空/price_asc/price_desc */
    private String sort;

    /** 价格上限，空或 0 表示不限 */
    private Double maxPrice;

    /** 页码（从 1 开始） */
    private Integer page;
}
