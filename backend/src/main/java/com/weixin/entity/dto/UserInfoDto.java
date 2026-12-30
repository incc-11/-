package com.weixin.entity.dto;

import lombok.Data;

/**
 * 用户信息 DTO：我的页和会员中心页共用
 */
@Data
public class UserInfoDto {

    private Integer id;

    private String nickname;

    /** 头像相对路径（存数据库） */
    private String avatar;

    /** 头像完整访问地址（host + / + avatar），为空时为空串 */
    private String avatar_url;

    /** 当前可用积分 */
    private Integer points;

    /** 累计获得积分（积分流水所有正数之和） */
    private Integer total_points;

    /** 当前可用优惠券数量 */
    private Integer coupon_count;

    /** 累计消费金额 */
    private Double price;
}
