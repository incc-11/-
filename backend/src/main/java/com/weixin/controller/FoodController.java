package com.weixin.controller;

import com.weixin.bean.FoodList;
import com.weixin.bean.OrderDtoList;
import com.weixin.bean.Param;
import com.weixin.bean.Result;
import com.weixin.entity.Category;
import com.weixin.entity.User;
import com.weixin.entity.dto.OrderDto;
import com.weixin.entity.dto.PayInfoDto;
import com.weixin.entity.dto.SettingDto;
import com.weixin.service.IFoodService;
import com.weixin.service.ISettingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜品/主页/订单控制器
 */
@RestController
@RequestMapping("/food")
public class FoodController {

    @Autowired
    private ISettingService settingService;

    @Autowired
    private IFoodService foodService;

    /**
     * 主页：返回主页需要的数据（轮播图、分类图标、广告图、促销信息）
     */
    @GetMapping("/index")
    public SettingDto index(HttpServletRequest request) {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return new SettingDto();
        }
        SettingDto settingDto = new SettingDto();
        try {
            settingDto = settingService.getSettingDto();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return settingDto;
    }

    /**
     * 菜单列表页：分类 + 菜品 + 促销规则（菜品附带 is_favorite）
     */
    @GetMapping("/list")
    public Result list(HttpServletRequest request) {
        Result result = new Result();
        try {
            result = foodService.list1(request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 全部菜品分类（搜索页分类筛选使用）
     */
    @GetMapping("/categories")
    public List<Category> categories() {
        try {
            return foodService.categories();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    /**
     * 搜索菜品：keyword 关键字、categoryId 分类、sort 排序、maxPrice 价格上限、page 页码
     */
    @GetMapping("/search")
    public FoodList search(Param param, HttpServletRequest request) {
        FoodList foodList = new FoodList();
        foodList.setTotal(0);
        foodList.setList(new ArrayList<>());
        try {
            foodList = foodService.search(param.getKeyword(), param.getCategoryId(),
                    param.getSort(), param.getMaxPrice(), param.getPage(), request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return foodList;
    }

    /**
     * 热门搜索词
     */
    @GetMapping("/hotSearch")
    public List<String> hotSearch() {
        try {
            return foodService.hotSearch();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return new ArrayList<>();
    }

    /**
     * 下单
     */
    @PostMapping("/createOrder")
    public Result createOrder(@RequestBody Param param, HttpServletRequest request) {
        Result result = new Result();
        try {
            result = foodService.createOrder(param.getOrder(), request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 订单详情
     */
    @PostMapping("/getOrderById")
    public OrderDto getOrderById(@RequestBody Param param, HttpServletRequest request) {
        OrderDto orderDto = new OrderDto();
        try {
            orderDto = foodService.getOrderById(param.getId(), request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orderDto;
    }

    /**
     * 订单备注
     */
    @PostMapping("/commentOrder")
    public Result commentOrder(@RequestBody Param param) {
        Result result = new Result();
        try {
            result = foodService.commentOrder(param.getId(), param.getComment());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 支付信息：订单应付金额 + 当前用户可选的优惠券（带是否可用标记）
     */
    @GetMapping("/payInfo")
    public PayInfoDto payInfo(Param param, HttpServletRequest request) {
        PayInfoDto payInfo = new PayInfoDto();
        payInfo.setCoupons(new ArrayList<>());
        try {
            payInfo = foodService.payInfo(param.getOrderId(), request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return payInfo;
    }

    /**
     * 支付（可传 userCouponId 使用优惠券，支付成功后按实付金额发放积分）
     */
    @PostMapping("/pay")
    public Result pay(@RequestBody Param param, HttpServletRequest request) {
        Result result = new Result();
        try {
            result = foodService.pay(param.getId(), param.getUserCouponId(), request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 取消订单
     */
    @PostMapping("/cancelOrder")
    public Result cancelOrder(@RequestBody Param param, HttpServletRequest request) {
        Result result = new Result();
        try {
            result = foodService.cancelOrder(param.getId(), request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 订单列表（分页，可按状态筛选）
     */
    @GetMapping("/orderlist")
    public OrderDtoList orderlist(Param param, HttpServletRequest request) {
        OrderDtoList orderDtoList = new OrderDtoList();
        try {
            orderDtoList = foodService.orderlist(param.getStatus(), param.getLast_id(), param.getRow(), request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orderDtoList;
    }

    /**
     * 消费记录
     */
    @GetMapping("/record")
    public OrderDtoList record(HttpServletRequest request) {
        OrderDtoList orderDtoList = new OrderDtoList();
        try {
            orderDtoList = foodService.record(request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return orderDtoList;
    }
}
