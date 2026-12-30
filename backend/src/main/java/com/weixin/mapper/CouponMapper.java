package com.weixin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weixin.entity.Coupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 优惠券模板表 Mapper
 */
@Mapper
public interface CouponMapper extends BaseMapper<Coupon> {

    /** 查询上架的优惠券，按兑换所需积分从低到高排序 */
    @Select("select * from coupon where status = 1 order by cost_points asc, id asc")
    List<Coupon> selectOnShelf();
}
