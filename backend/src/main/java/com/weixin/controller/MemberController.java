package com.weixin.controller;

import com.weixin.bean.Param;
import com.weixin.bean.PointRecordList;
import com.weixin.bean.Result;
import com.weixin.entity.dto.CouponDto;
import com.weixin.entity.dto.MyCouponDto;
import com.weixin.entity.dto.UserInfoDto;
import com.weixin.service.IMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.List;

/**
 * 会员积分控制器
 */
@RestController
@RequestMapping("/member")
public class MemberController {

    @Autowired
    private IMemberService memberService;

    /**
     * 会员信息：当前积分、累计获得、可用优惠券数量
     */
    @GetMapping("/info")
    public UserInfoDto info(HttpServletRequest request) {
        try {
            return memberService.info(request);
        } catch (Exception e) {
            e.printStackTrace();
            return new UserInfoDto();
        }
    }

    /**
     * 积分流水分页
     */
    @GetMapping("/records")
    public PointRecordList records(Param param, HttpServletRequest request) {
        try {
            return memberService.records(param.getPage(), request);
        } catch (Exception e) {
            e.printStackTrace();
            return new PointRecordList();
        }
    }

    /**
     * 可兑换的优惠券列表
     */
    @GetMapping("/coupons")
    public List<CouponDto> coupons(HttpServletRequest request) {
        try {
            return memberService.coupons(request);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    /**
     * 积分兑换优惠券
     */
    @PostMapping("/exchange")
    public Result exchange(@RequestBody Param param, HttpServletRequest request) {
        Result result = new Result();
        result.setSuccess(false);
        try {
            result = memberService.exchange(param.getCouponId(), request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 我的优惠券列表
     */
    @GetMapping("/myCoupons")
    public List<MyCouponDto> myCoupons(HttpServletRequest request) {
        try {
            return memberService.myCoupons(request);
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }
}
