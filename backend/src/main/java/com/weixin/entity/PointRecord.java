package com.weixin.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 积分流水表实体类（points 正数为获得、负数为消耗）
 */
@Data
@TableName("point_record")
public class PointRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    /** 正数获得，负数消耗 */
    private Integer points;

    /** pay 支付获得 / exchange 兑换消耗 */
    private String type;

    private String remark;

    /** 关联订单 id（支付获得时写入） */
    private Integer orderId;

    private LocalDateTime createTime;
}
