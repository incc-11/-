package com.weixin.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.weixin.entity.PointRecord;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 积分流水 DTO
 */
@Data
public class PointRecordDto {

    private Integer id;

    /** 正数获得，负数消耗 */
    private Integer points;

    /** pay 支付获得 / exchange 兑换消耗 */
    private String type;

    private String remark;

    private Integer order_id;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime create_time;

    public static PointRecordDto entityToDto(PointRecord entity) {
        if (entity == null) return null;
        PointRecordDto dto = new PointRecordDto();
        BeanUtils.copyProperties(entity, dto);
        dto.setCreate_time(entity.getCreateTime());
        return dto;
    }

    public static List<PointRecordDto> entityToDtoList(List<PointRecord> entitys) {
        if (entitys == null) return null;
        List<PointRecordDto> list = new ArrayList<>();
        entitys.forEach(entity -> list.add(entityToDto(entity)));
        return list;
    }
}
