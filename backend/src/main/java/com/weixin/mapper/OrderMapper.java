package com.weixin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weixin.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

/**
 * 订单表 Mapper
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @Select("select * from order1 where user_id=#{userId} and is_pay=1 order by id DESC")
    List<Order> selectByUserIdAndPayedOrderByIdDESC(@Param("userId") Integer userId);

    @Select("select * from order1 where user_id=#{userId} and id<#{id} order by id desc limit 0, #{row}")
    List<Order> selectAPage(@Param("id") Integer id, @Param("userId") Integer userId, @Param("row") Integer row);

    @Select("select * from order1 where user_id=#{userId} order by id desc limit 0, #{row}")
    List<Order> selectAPage1(@Param("userId") Integer userId, @Param("row") Integer row);

    /**
     * 按状态分页查询订单（status 为空或小于 0 时查全部，lastId 大于 0 时加载下一页）
     */
    @Select("<script>" +
            "select * from order1 where user_id = #{userId} " +
            "<if test='status != null and status &gt;= 0'> and status = #{status} </if>" +
            "<if test='lastId != null and lastId &gt; 0'> and id &lt; #{lastId} </if>" +
            " order by id desc limit 0, #{row}" +
            "</script>")
    List<Order> selectPageByStatus(@Param("userId") Integer userId,
                                   @Param("status") Integer status,
                                   @Param("lastId") Integer lastId,
                                   @Param("row") Integer row);

    /**
     * 取消订单：只有本人、待支付且未支付的订单才能取消，返回受影响行数
     */
    @Update("update order1 set status = 3, cancel_time = now() " +
            "where id = #{orderId} and user_id = #{userId} and status = 0 and is_pay = 0")
    int cancelOrder(@Param("orderId") Integer orderId, @Param("userId") Integer userId);

    /**
     * 支付订单：只有待支付且未支付的订单才能修改为已支付，返回受影响行数
     * 同时写入实付金额、使用的优惠券 id 与抵扣金额
     */
    @Update("update order1 set is_pay = 1, pay_time = now(), status = 1, " +
            "price = #{price}, user_coupon_id = #{userCouponId,jdbcType=INTEGER}, coupon_discount = #{couponDiscount} " +
            "where id = #{orderId} and user_id = #{userId} and is_pay = 0 and status = 0")
    int markPaid(@Param("orderId") Integer orderId, @Param("userId") Integer userId,
                 @Param("price") Double price, @Param("userCouponId") Integer userCouponId,
                 @Param("couponDiscount") Double couponDiscount);
}
