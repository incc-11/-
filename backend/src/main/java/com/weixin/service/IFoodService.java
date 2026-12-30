package com.weixin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.weixin.bean.FoodList;
import com.weixin.bean.OrderDtoList;
import com.weixin.bean.Result;
import com.weixin.entity.Category;
import com.weixin.entity.Food;
import com.weixin.entity.dto.FoodDto;
import com.weixin.entity.dto.OrderDto;
import com.weixin.entity.dto.PayInfoDto;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 菜品服务接口
 */
public interface IFoodService extends IService<Food> {

    /** 查询全部菜品（图片地址拼接 host） */
    List<Food> selectAll();

    /** 菜单列表页数据：分类 + 菜品 + 促销规则（菜品附带当前用户的 is_favorite） */
    Result list1(HttpServletRequest request);

    /** 查询全部菜品分类（搜索页 picker 使用） */
    List<Category> categories();

    /** 搜索菜品：关键字、分类、价格上限、排序、分页 */
    FoodList search(String keyword, Integer categoryId, String sort, Double maxPrice,
                    Integer page, HttpServletRequest request);

    /** 热门搜索词（读取 setting 表的 hot_search 配置） */
    List<String> hotSearch();

    /** 下单 */
    Result createOrder(List<FoodDto> order, HttpServletRequest request);

    /** 根据订单 id 查询订单详情 */
    OrderDto getOrderById(Integer orderId, HttpServletRequest request);

    /** 订单备注 */
    Result commentOrder(Integer orderId, String comment);

    /** 支付信息：订单应付金额 + 当前用户未使用的优惠券（带是否可用标记），支付弹层使用 */
    PayInfoDto payInfo(Integer orderId, HttpServletRequest request);

    /** 支付（可选用优惠券抵扣，按实付金额发放积分并写入积分流水） */
    Result pay(Integer orderId, Integer userCouponId, HttpServletRequest request);

    /** 取消订单（只有本人的待支付订单可以取消） */
    Result cancelOrder(Integer orderId, HttpServletRequest request);

    /** 订单列表（分页，可按状态筛选） */
    OrderDtoList orderlist(Integer status, Integer last_id, Integer row, HttpServletRequest request);

    /** 消费记录 */
    OrderDtoList record(HttpServletRequest request);
}
