package com.weixin.entity.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.weixin.entity.Order;
import com.weixin.tool.Tool;
import org.springframework.beans.BeanUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 订单 DTO
 */
@Data
public class OrderDto {
    private String sn;
    private String code;
    private Boolean is_pay;

    private Integer userId;
    private Double price;
    private Double promotion;
    /** 支付时使用的用户优惠券 id（user_coupon.id） */
    private Integer user_coupon_id;
    /** 优惠券抵扣金额（未用券为 0） */
    private Double coupon_discount;
    /** 使用的优惠券名称（订单详情展示用，未用券为空） */
    private String coupon_name;
    private Integer number;
    private String comment;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime create_time;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime pay_time;
    private Integer isPay;

    /** 订单状态：0 待支付、1 已支付、3 已取消 */
    private Integer status;
    /** 状态中文文字，前端直接展示 */
    private String status_text;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime cancel_time;

    private List<FoodDto> order_food;

    private Integer id;
    private String first_food_name;

    public static OrderDto entityToDto(Order entity) {
        if (entity == null) return null;
        OrderDto dto = new OrderDto();
        BeanUtils.copyProperties(entity, dto);
        dto.setCreate_time(entity.getCreateTime());
        dto.setPay_time(entity.getPayTime());
        dto.setCancel_time(entity.getCancelTime());
        dto.setUser_coupon_id(entity.getUserCouponId());
        dto.setCoupon_discount(entity.getCouponDiscount() == null ? 0.0 : entity.getCouponDiscount());
        dto.setIs_pay(entity.getIsPay() > 0);
        dto.setStatus(entity.getStatus() == null ? 0 : entity.getStatus());
        dto.setStatus_text(statusText(dto.getStatus()));
        // 订单编号、取餐码由订单 id 生成：订单列表、消费记录、订单详情都要用，
        // 放在这里统一生成，避免个别接口漏掉导致前端显示 null
        if (entity.getId() != null) {
            dto.setSn("WX" + Tool.padString(entity.getId().toString(), 14, '0', true));
            dto.setCode("A" + Tool.padString(entity.getId().toString(), 2, '0', true));
        }
        return dto;
    }

    /** 把状态数字转换为页面显示文字 */
    public static String statusText(Integer status) {
        if (status == null) return "待支付";
        switch (status) {
            case 1: return "已支付";
            case 3: return "已取消";
            default: return "待支付";
        }
    }

    public static List<OrderDto> entityToDtoList(List<Order> entitys) {
        if (entitys == null) return null;
        List<OrderDto> orderDtos = new ArrayList<>();
        entitys.forEach(entity -> orderDtos.add(entityToDto(entity)));
        return orderDtos;
    }
}
