package com.weixin.bean;

import com.weixin.entity.dto.PointRecordDto;
import lombok.Data;

import java.util.List;

/**
 * 积分流水分页返回数据
 */
@Data
public class PointRecordList {

    /** 流水总条数 */
    private Integer total;

    /** 是否还有下一页 */
    private Boolean has_more;

    private List<PointRecordDto> list;
}
