package com.weixin.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 系统配置表实体类（key-value 形式）
 */
@Data
@TableName("setting")
public class Setting {

    /** 配置项名称 */
    @TableId
    private String name;

    /** 配置项的值（字符串） */
    private String value;
}
