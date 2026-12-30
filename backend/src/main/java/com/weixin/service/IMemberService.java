package com.weixin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.weixin.bean.PointRecordList;
import com.weixin.bean.Result;
import com.weixin.entity.PointRecord;
import com.weixin.entity.dto.CouponDto;
import com.weixin.entity.dto.MyCouponDto;
import com.weixin.entity.dto.UserInfoDto;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 会员积分服务接口
 */
public interface IMemberService extends IService<PointRecord> {

    /** 会员信息：当前积分、累计获得、可用优惠券数量 */
    UserInfoDto info(HttpServletRequest request);

    /** 积分流水分页 */
    PointRecordList records(Integer page, HttpServletRequest request);

    /** 可兑换的优惠券模板列表 */
    List<CouponDto> coupons(HttpServletRequest request);

    /** 积分兑换优惠券 */
    Result exchange(Integer couponId, HttpServletRequest request);

    /** 我的优惠券列表 */
    List<MyCouponDto> myCoupons(HttpServletRequest request);

    /** 支付成功后按订单实付金额发放积分并写入流水，返回发放的积分数 */
    int awardForOrder(Integer userId, Integer orderId, Double amount);
}
