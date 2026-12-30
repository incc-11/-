package com.weixin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.weixin.bean.PointRecordList;
import com.weixin.bean.Result;
import com.weixin.entity.Coupon;
import com.weixin.entity.PointRecord;
import com.weixin.entity.User;
import com.weixin.entity.UserCoupon;
import com.weixin.entity.dto.CouponDto;
import com.weixin.entity.dto.MyCouponDto;
import com.weixin.entity.dto.PointRecordDto;
import com.weixin.entity.dto.UserInfoDto;
import com.weixin.mapper.CouponMapper;
import com.weixin.mapper.PointRecordMapper;
import com.weixin.mapper.UserCouponMapper;
import com.weixin.mapper.UserMapper;
import com.weixin.service.IMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 会员积分服务实现类（积分展示、流水、优惠券兑换）
 */
@Service
public class MemberServiceImpl extends ServiceImpl<PointRecordMapper, PointRecord> implements IMemberService {

    /** 积分流水每页条数 */
    private static final int RECORD_PAGE_SIZE = 10;

    @Autowired
    private PointRecordMapper pointRecordMapper;
    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private UserCouponMapper userCouponMapper;
    @Autowired
    private UserMapper userMapper;

    @Value("${host}")
    private String host;

    /**
     * 从 session 取当前用户 id 后重新查询数据库，保证积分等数据是最新的
     */
    private User currentUser(HttpServletRequest request) {
        if (request == null) return null;
        HttpSession session = request.getSession();
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null || sessionUser.getId() == null) return null;
        return userMapper.selectById(sessionUser.getId());
    }

    private String buildAvatarUrl(String avatar) {
        if (avatar == null || avatar.isEmpty()) return "";
        if (avatar.startsWith("http")) return avatar;
        return host + "/" + avatar;
    }

    /**
     * 会员信息：当前积分、累计获得积分、可用优惠券数量
     */
    @Override
    public UserInfoDto info(HttpServletRequest request) {
        UserInfoDto dto = new UserInfoDto();
        User user = currentUser(request);
        if (user == null) return dto;

        dto.setId(user.getId());
        dto.setNickname(user.getNickname());
        dto.setAvatar(user.getAvatar());
        dto.setAvatar_url(buildAvatarUrl(user.getAvatar()));
        dto.setPoints(user.getPoints() == null ? 0 : user.getPoints());
        dto.setPrice(user.getPrice());
        Integer earned = pointRecordMapper.sumEarned(user.getId());
        dto.setTotal_points(earned == null ? 0 : earned);
        dto.setCoupon_count(userCouponMapper.countAvailable(user.getId()));
        return dto;
    }

    /**
     * 积分流水分页（page 从 1 开始）
     */
    @Override
    public PointRecordList records(Integer page, HttpServletRequest request) {
        PointRecordList result = new PointRecordList();
        result.setTotal(0);
        result.setHas_more(false);
        result.setList(new ArrayList<>());

        User user = currentUser(request);
        if (user == null) return result;

        if (page == null || page < 1) page = 1;
        int total = pointRecordMapper.countByUserId(user.getId());
        List<PointRecord> records = pointRecordMapper.selectPage(user.getId(),
                (page - 1) * RECORD_PAGE_SIZE, RECORD_PAGE_SIZE);

        result.setTotal(total);
        result.setList(PointRecordDto.entityToDtoList(records));
        result.setHas_more(page * RECORD_PAGE_SIZE < total);
        return result;
    }

    /**
     * 可兑换的优惠券模板列表（附带当前积分是否足够兑换的标记）
     */
    @Override
    public List<CouponDto> coupons(HttpServletRequest request) {
        User user = currentUser(request);
        if (user == null) return new ArrayList<>();
        int points = user.getPoints() == null ? 0 : user.getPoints();
        return CouponDto.entityToDtoList(couponMapper.selectOnShelf(), points);
    }

    /**
     * 积分兑换优惠券：
     * 1. 条件扣减积分（points >= 所需积分），受影响行数为 0 即积分不足
     * 2. 插入 user_coupon 记录，计算过期时间
     * 3. 插入一条负数积分流水
     * 全部在一个事务中完成
     */
    @Override
    @Transactional
    public Result exchange(Integer couponId, HttpServletRequest request) {
        Result result = new Result();
        result.setSuccess(false);

        User user = currentUser(request);
        if (user == null) {
            result.setMessage("请先登录");
            return result;
        }
        if (couponId == null) {
            result.setMessage("优惠券不存在");
            return result;
        }
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() == null || coupon.getStatus() != 1) {
            result.setMessage("优惠券不存在或已下架");
            return result;
        }

        // 原子扣减积分，积分不足时 rows = 0
        int rows = userMapper.deductPoints(user.getId(), coupon.getCostPoints());
        if (rows == 0) {
            result.setMessage("积分不足，兑换失败");
            return result;
        }

        LocalDateTime now = LocalDateTime.now();

        // 写入用户优惠券
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(user.getId());
        userCoupon.setCouponId(coupon.getId());
        userCoupon.setStatus(0);
        userCoupon.setExchangeTime(now);
        int validDays = coupon.getValidDays() == null ? 30 : coupon.getValidDays();
        userCoupon.setExpireTime(now.plusDays(validDays));
        userCouponMapper.insert(userCoupon);

        // 写入兑换消耗的积分流水（负数）
        PointRecord record = new PointRecord();
        record.setUserId(user.getId());
        record.setPoints(-coupon.getCostPoints());
        record.setType("exchange");
        record.setRemark("兑换优惠券：" + coupon.getName());
        record.setCreateTime(now);
        pointRecordMapper.insert(record);

        // 刷新 session 中的用户信息
        request.getSession().setAttribute("user", userMapper.selectById(user.getId()));

        result.setSuccess(true);
        result.setMessage("兑换成功，优惠券已放入我的优惠券");
        return result;
    }

    /**
     * 我的优惠券列表：查询时把已过期的未使用券自动更新为“已过期”
     */
    @Override
    public List<MyCouponDto> myCoupons(HttpServletRequest request) {
        List<MyCouponDto> result = new ArrayList<>();
        User user = currentUser(request);
        if (user == null) return result;

        List<UserCoupon> userCoupons = userCouponMapper.selectByUserId(user.getId());
        LocalDateTime now = LocalDateTime.now();

        for (UserCoupon userCoupon : userCoupons) {
            // 未使用但已超过有效期的券，状态改为 2 已过期
            if (userCoupon.getStatus() != null && userCoupon.getStatus() == 0
                    && userCoupon.getExpireTime() != null
                    && userCoupon.getExpireTime().isBefore(now)) {
                userCoupon.setStatus(2);
                userCouponMapper.updateById(userCoupon);
            }

            Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
            MyCouponDto dto = new MyCouponDto();
            dto.setId(userCoupon.getId());
            dto.setCoupon_id(userCoupon.getCouponId());
            if (coupon != null) {
                dto.setName(coupon.getName());
                dto.setDiscount_amount(coupon.getDiscountAmount());
                dto.setMin_amount(coupon.getMinAmount());
            }
            Integer status = userCoupon.getStatus() == null ? 0 : userCoupon.getStatus();
            dto.setStatus(status);
            dto.setStatus_text(statusText(status));
            dto.setExchange_time(userCoupon.getExchangeTime());
            dto.setExpire_time(userCoupon.getExpireTime());
            dto.setUse_time(userCoupon.getUseTime());
            result.add(dto);
        }
        return result;
    }

    /**
     * 支付成功时发放积分：1 元 = 1 积分（向下取整），并写入积分流水
     * 该方法在 FoodServiceImpl.pay() 的事务中被调用
     */
    @Override
    @Transactional
    public int awardForOrder(Integer userId, Integer orderId, Double amount) {
        if (userId == null || amount == null) return 0;
        int points = (int) Math.floor(amount);
        if (points <= 0) return 0;

        userMapper.addPoints(userId, points);

        PointRecord record = new PointRecord();
        record.setUserId(userId);
        record.setPoints(points);
        record.setType("pay");
        record.setRemark("支付订单 #" + orderId);
        record.setOrderId(orderId);
        record.setCreateTime(LocalDateTime.now());
        pointRecordMapper.insert(record);
        return points;
    }

    private String statusText(Integer status) {
        if (status == null) return "未使用";
        switch (status) {
            case 1: return "已使用";
            case 2: return "已过期";
            default: return "未使用";
        }
    }
}
