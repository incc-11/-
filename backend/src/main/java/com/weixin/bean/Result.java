package com.weixin.bean;

import com.weixin.entity.OrderFood;
import com.weixin.entity.dto.CategoryDto;
import lombok.Data;

import java.util.List;

/**
 * 返回给客户端的数据封装类（与老师 food1 参考一致：扁平结构）
 */
@Data
public class Result {

    private String token;

    /** 是否已登录 */
    private Boolean isLogin;

    /** 本次操作是否成功（扩展接口使用，如收藏、取消订单、兑换、支付） */
    private Boolean success;

    /** 收藏操作后的最新收藏状态：true 已收藏、false 已取消 */
    private Boolean isFavorite;

    private Integer credit;

    private String err;

    /** 促销规则列表 */
    private List<Promotion> promotion;

    /** 菜单列表（分类 -> 菜品） */
    private List<CategoryDto> list;

    /** 下单后返回的订单 id */
    private Integer order_id;

    private String sessionId;

    private String message;

    private List<OrderFood> orderFoods;
}
