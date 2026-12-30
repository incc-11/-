package com.weixin.bean;

import lombok.Data;

/**
 * 微信登录返回的数据
 * 对应微信接口 jscode2session 的返回结果
 */
@Data
public class WxSession {

    /** 用户唯一标识 */
    private String openid;

    /** 会话密钥 */
    private String session_key;

    /** 用户在开放平台的唯一标识（可选） */
    private String unionid;

    /** 错误码 */
    private Integer errcode;

    /** 错误信息 */
    private String errmsg;
}
