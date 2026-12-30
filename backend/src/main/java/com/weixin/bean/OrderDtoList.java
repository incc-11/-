package com.weixin.bean;

import com.weixin.entity.dto.OrderDto;
import lombok.Data;

import java.util.List;

/**
 * 订单列表（分页）返回数据
 */
@Data
public class OrderDtoList {
    private Integer last_id;
    private List<OrderDto> list;
}
