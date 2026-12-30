package com.weixin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weixin.entity.OrderFood;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 订单-菜品关联表 Mapper
 */
@Mapper
public interface OrderFoodMapper extends BaseMapper<OrderFood> {

    /** 批量插入订单菜品（见 resources/mapper/OrderFoodMapper.xml） */
    void insertBatch(List<OrderFood> orderFoods);

    @Select("select * from order_food where order_id=#{orderId}")
    List<OrderFood> selectByOrderId(Integer orderId);

    @Select("select food_id from order_food where order_id=#{orderId} limit 0,1")
    Integer selectFoodIdById(Integer orderId);
}
