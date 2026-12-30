package com.weixin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weixin.entity.UserCoupon;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 用户优惠券表 Mapper
 */
@Mapper
public interface UserCouponMapper extends BaseMapper<UserCoupon> {

    /** 查询某用户兑换的全部优惠券，按兑换时间倒序 */
    @Select("select * from user_coupon where user_id = #{userId} order by id desc")
    List<UserCoupon> selectByUserId(@Param("userId") Integer userId);

    /** 统计某用户当前可用的优惠券数量（未使用且未过期） */
    @Select("select count(*) from user_coupon where user_id = #{userId} and status = 0 " +
            "and (expire_time is null or expire_time > now())")
    int countAvailable(@Param("userId") Integer userId);

    /**
     * 支付时核销优惠券：只有本人的、未使用且未过期的券才会被更新为已使用，返回受影响行数
     * 条件更新可防止同一张券被并发重复使用
     */
    @Update("update user_coupon set status = 1, use_time = now() " +
            "where id = #{id} and user_id = #{userId} and status = 0 " +
            "and (expire_time is null or expire_time > now())")
    int useCoupon(@Param("id") Integer id, @Param("userId") Integer userId);

    /**
     * 撤销核销：支付失败（订单状态已被改变）时把刚占用的券恢复为未使用
     */
    @Update("update user_coupon set status = 0, use_time = null " +
            "where id = #{id} and user_id = #{userId} and status = 1")
    int releaseCoupon(@Param("id") Integer id, @Param("userId") Integer userId);
}
