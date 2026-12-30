package com.weixin.entity.dto;

import com.weixin.entity.Coupon;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 优惠券模板 DTO（会员中心“积分兑换”页使用）
 */
@Data
public class CouponDto {

    private Integer id;

    private String name;

    /** 兑换所需积分 */
    private Integer cost_points;

    /** 券面额 */
    private Double discount_amount;

    /** 使用门槛 */
    private Double min_amount;

    /** 兑换后有效天数 */
    private Integer valid_days;

    private Integer status;

    /** 当前用户积分是否足够兑换 */
    private Boolean can_exchange;

    public static CouponDto entityToDto(Coupon entity, int userPoints) {
        if (entity == null) return null;
        CouponDto dto = new CouponDto();
        BeanUtils.copyProperties(entity, dto);
        dto.setCost_points(entity.getCostPoints());
        dto.setDiscount_amount(entity.getDiscountAmount());
        dto.setMin_amount(entity.getMinAmount());
        dto.setValid_days(entity.getValidDays());
        dto.setCan_exchange(userPoints >= entity.getCostPoints());
        return dto;
    }

    public static List<CouponDto> entityToDtoList(List<Coupon> entitys, int userPoints) {
        if (entitys == null) return null;
        List<CouponDto> list = new ArrayList<>();
        entitys.forEach(entity -> list.add(entityToDto(entity, userPoints)));
        return list;
    }
}
