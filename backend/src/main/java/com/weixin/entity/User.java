package com.weixin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

/**
 * 用户表实体类
 */
@Data
@TableName("user")
public class User {

    /** 主键 */
    @TableId(type = IdType.AUTO)
    private Integer id;

    /** 微信用户唯一标识 openid */
    private String openid;

    /** 用户昵称（我的页保存） */
    private String nickname;

    /** 头像相对路径，如 uploads/avatar/xxx.jpg，为空时前端显示默认头像 */
    private String avatar;

    /** 累计消费金额 */
    private Double price;

    /** 当前可用积分（与 price 分开，不要混用） */
    private Integer points;

    /** 创建时间 */
    private Date createTime;
}
