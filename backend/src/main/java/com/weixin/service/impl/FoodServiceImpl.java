package com.weixin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.weixin.bean.FoodList;
import com.weixin.bean.OrderDtoList;
import com.weixin.bean.Promotion;
import com.weixin.bean.Result;
import com.weixin.entity.Category;
import com.weixin.entity.Coupon;
import com.weixin.entity.Food;
import com.weixin.entity.Order;
import com.weixin.entity.OrderFood;
import com.weixin.entity.Setting;
import com.weixin.entity.User;
import com.weixin.entity.UserCoupon;
import com.weixin.entity.dto.CategoryDto;
import com.weixin.entity.dto.FoodDto;
import com.weixin.entity.dto.OrderDto;
import com.weixin.entity.dto.PayCouponDto;
import com.weixin.entity.dto.PayInfoDto;
import com.weixin.entity.dto.SettingDto;
import com.weixin.mapper.CategoryMapper;
import com.weixin.mapper.CouponMapper;
import com.weixin.mapper.FavoriteMapper;
import com.weixin.mapper.FoodMapper;
import com.weixin.mapper.OrderFoodMapper;
import com.weixin.mapper.OrderMapper;
import com.weixin.mapper.SettingMapper;
import com.weixin.mapper.UserCouponMapper;
import com.weixin.mapper.UserMapper;
import com.weixin.service.IFoodService;
import com.weixin.service.IMemberService;
import com.weixin.tool.Tool;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.lang.reflect.Type;
import java.text.DecimalFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 菜品服务实现类（菜单 + 搜索 + 下单 + 订单详情 + 支付 + 订单取消 + 订单列表 + 消费记录）
 */
@Service
public class FoodServiceImpl extends ServiceImpl<FoodMapper, Food> implements IFoodService {

    /** 搜索页每页显示的菜品数量 */
    private static final int SEARCH_PAGE_SIZE = 10;

    @Autowired
    private FoodMapper foodMapper;
    @Autowired
    private SettingMapper settingMapper;
    @Autowired
    private CategoryMapper categoryMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private OrderFoodMapper orderFoodMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private UserCouponMapper userCouponMapper;
    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private IMemberService memberService;

    @Value("${host}")
    private String host;

    /**
     * 菜单列表页数据：分类（含菜品） + 促销规则
     * 每个菜品附带 is_favorite，表示当前登录用户是否已收藏
     */
    @Override
    public Result list1(HttpServletRequest request) {
        Result result = new Result();

        List<Category> categories = categoryMapper.selectAllOrderBySortAsc();
        List<CategoryDto> categoryDtos = CategoryDto.entityToDtoList(categories, this.selectAll());

        // 当前用户收藏的菜品 id 集合，用于给菜品打上收藏标记
        Set<Integer> favoriteIds = getFavoriteFoodIds(request);
        if (categoryDtos != null) {
            for (CategoryDto category : categoryDtos) {
                if (category.getFood() == null) continue;
                for (FoodDto food : category.getFood()) {
                    food.setIs_favorite(favoriteIds.contains(food.getId()));
                    if (food.getNumber() == null) food.setNumber(0);
                }
            }
        }
        result.setList(categoryDtos);

        List<Setting> settings = settingMapper.selectAll();
        SettingDto settingDto = SettingDto.toSettingDto(settings, host);

        Gson gson = new Gson();
        Type listType = new TypeToken<List<Promotion>>() {}.getType();
        List<Promotion> promotions = gson.fromJson(settingDto.getPromotion(), listType);

        result.setPromotion(promotions);
        return result;
    }

    /**
     * 查询全部菜品分类（搜索页的分类筛选 picker 使用）
     */
    @Override
    public List<Category> categories() {
        return categoryMapper.selectAllOrderBySortAsc();
    }

    /**
     * 搜索菜品：按名称模糊查询，可按分类、价格上限筛选，按价格排序，分页返回
     * 写法出处：整体流程仿实验3 的 list1（查数据 → toDto 转换 → 返回 List bean）；
     *           total + 分页列表一起返回仿实验3 订单列表 OrderDtoList 的思路；
     *           每页 10 条、limit offset,size 仿实验3 OrderMapper.selectAPage 的 limit 0,row
     */
    @Override
    public FoodList search(String keyword, Integer categoryId, String sort, Double maxPrice,
                           Integer page, HttpServletRequest request) {
        if (page == null || page < 1) page = 1;
        String kw = keyword == null ? "" : keyword.trim();
        if (categoryId != null && categoryId <= 0) categoryId = null;
        if (maxPrice != null && maxPrice <= 0) maxPrice = null;
        if (sort == null || sort.trim().isEmpty()) sort = null;

        int total = foodMapper.countSearch(kw, categoryId, maxPrice);
        int offset = (page - 1) * SEARCH_PAGE_SIZE;
        List<Food> foods = foodMapper.searchList(kw, categoryId, sort, maxPrice, offset, SEARCH_PAGE_SIZE);

        FoodList foodList = new FoodList();
        foodList.setTotal(total);
        foodList.setList(toDtoListWithFavorite(foods, request));
        return foodList;
    }

    /**
     * 热门搜索词：从 setting 表读取 name=hot_search 的 JSON 数组
     * 写法出处：实验3 SettingServiceImpl 从 setting 表按 name 取 value 的方式（appid/secret 就是这么取的），
     *          再用项目已引入的 Gson 把 JSON 数组解析成 List<String>；没配置时给默认词
     */
    @Override
    public List<String> hotSearch() {
        List<Setting> settings = settingMapper.selectAll();
        String value = null;
        for (Setting setting : settings) {
            if ("hot_search".equals(setting.getName())) {
                value = setting.getValue();
                break;
            }
        }
        List<String> words = new ArrayList<>();
        if (value != null && !value.isEmpty()) {
            try {
                Gson gson = new Gson();
                Type listType = new TypeToken<List<String>>() {}.getType();
                words = gson.fromJson(value, listType);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if (words == null || words.isEmpty()) {
            words = new ArrayList<>(Arrays.asList("奶茶", "咖啡", "小炒", "粥", "松饼"));
        }
        return words;
    }

    /**
     * 下单：根据前端传来的菜品列表创建订单和订单明细，返回订单 id
     */
    @Override
    public Result createOrder(List<FoodDto> order, HttpServletRequest request) {
        Result result = new Result();

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            result.setSuccess(false);
            result.setMessage("请先登录");
            return result;
        }

        Order newOrder = new Order();
        List<OrderFood> orderFoods = new ArrayList<>();
        order.forEach(o -> {
            if (o != null) {
                OrderFood orderFood = new OrderFood();
                orderFood.setFoodId(o.getId());
                orderFood.setNumber(o.getNumber());
                orderFood.setPrice(o.getPrice());
                orderFoods.add(orderFood);
                newOrder.setPrice(newOrder.getPrice() + o.getPrice() * o.getNumber());
                newOrder.setNumber(newOrder.getNumber() + o.getNumber());
            }
        });

        // 计算满减优惠
        List<Setting> settings = settingMapper.selectAll();
        SettingDto settingDto = SettingDto.toSettingDto(settings, host);
        Gson gson = new Gson();
        Type listType = new TypeToken<List<Promotion>>() {}.getType();
        List<Promotion> promotions = gson.fromJson(settingDto.getPromotion(), listType);

        Promotion promotion = new Promotion();
        promotion.setPromotionDiff(0.0);
        promotion.setPromotionPrice(0.0);
        promotions.forEach(p -> {
            Double promotionDiff2 = newOrder.getPrice() - p.getK();
            if (promotionDiff2 > 0 && promotionDiff2 > promotion.getPromotionDiff())
                promotion.setPromotionPrice(p.getV().doubleValue());
            else
                promotion.setPromotionDiff(promotionDiff2);
        });

        newOrder.setUserId(user.getId());
        newOrder.setPrice(newOrder.getPrice() - promotion.getPromotionPrice());
        newOrder.setComment("");
        // 新订单初始状态为待支付
        newOrder.setStatus(0);
        orderMapper.insert(newOrder);

        orderFoods.forEach(o -> o.setOrderId(newOrder.getId()));
        orderFoodMapper.insertBatch(orderFoods);

        result.setOrder_id(newOrder.getId());
        return result;
    }

    /**
     * 根据订单 id 查询订单详情（含菜品明细）
     */
    @Override
    public OrderDto getOrderById(Integer orderId, HttpServletRequest request) {
        OrderDto orderDto = new OrderDto();
        Order order = orderMapper.selectById(orderId);

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");

        if (order == null || user == null || order.getUserId() == null
                || !order.getUserId().equals(user.getId())) {
            return orderDto;
        }

        orderDto = OrderDto.entityToDto(order);
        orderDto.setSn("WX" + Tool.padString(order.getId().toString(), 14, '0', true));
        orderDto.setCode("A" + Tool.padString(order.getId().toString(), 2, '0', true));
        orderDto.setIs_pay(order.getIsPay() == 0 ? false : true);

        // 如果支付时用了优惠券，查出优惠券名称给前端展示“优惠券抵扣（5元优惠券）”
        if (order.getUserCouponId() != null) {
            UserCoupon userCoupon = userCouponMapper.selectById(order.getUserCouponId());
            if (userCoupon != null) {
                Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
                if (coupon != null) {
                    orderDto.setCoupon_name(coupon.getName());
                }
            }
        }

        List<FoodDto> order_food = new ArrayList<>();
        List<OrderFood> orderFoods = orderFoodMapper.selectByOrderId(order.getId());
        orderFoods.forEach(orderFood -> {
            Food food = foodMapper.selectById(orderFood.getFoodId());
            if (food != null && food.getStatus() != null && food.getStatus().equals(1)) {
                FoodDto foodDto = FoodDto.entityToDto(food);
                foodDto.setImage_url(host + "/" + food.getImageUrl());
                foodDto.setNumber(orderFood.getNumber());
                order_food.add(foodDto);
            }
        });

        orderDto.setOrder_food(order_food);
        orderDto.setId(order.getId());
        return orderDto;
    }

    /**
     * 订单备注（未支付且未取消时才能添加）
     */
    @Override
    public Result commentOrder(Integer orderId, String comment) {
        Result result = new Result();
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getIsPay().equals(1)) {
            result.setMessage("订单备注添加失败");
            return result;
        }

        order.setComment(comment);
        orderMapper.updateById(order);
        result.setMessage("订单备注添加成功");
        return result;
    }

    /**
     * 支付信息：给前端支付弹层使用
     * 返回订单当前应付金额，以及当前用户手上未使用且未过期的优惠券；
     * 每张券根据订单金额判断是否达到使用门槛（usable + reason），可用的排前面、面额大的排前面
     */
    @Override
    public PayInfoDto payInfo(Integer orderId, HttpServletRequest request) {
        PayInfoDto payInfo = new PayInfoDto();
        payInfo.setCoupons(new ArrayList<>());

        HttpSession session = request.getSession();
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null || orderId == null) return payInfo;

        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getUserId() == null
                || !order.getUserId().equals(sessionUser.getId())) {
            return payInfo;
        }

        double price = order.getPrice() == null ? 0.0 : order.getPrice();
        payInfo.setOrder_id(order.getId());
        payInfo.setPrice(price);

        List<UserCoupon> userCoupons = userCouponMapper.selectByUserId(sessionUser.getId());
        LocalDateTime now = LocalDateTime.now();
        List<PayCouponDto> list = new ArrayList<>();
        for (UserCoupon userCoupon : userCoupons) {
            if (userCoupon.getStatus() == null || userCoupon.getStatus() != 0) continue;
            // 超过有效期：顺手标记为已过期，不再出现在支付弹层里
            if (userCoupon.getExpireTime() != null && userCoupon.getExpireTime().isBefore(now)) {
                userCoupon.setStatus(2);
                userCouponMapper.updateById(userCoupon);
                continue;
            }
            Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
            if (coupon == null) continue;

            PayCouponDto dto = new PayCouponDto();
            dto.setId(userCoupon.getId());
            dto.setName(coupon.getName());
            dto.setDiscount_amount(coupon.getDiscountAmount());
            dto.setMin_amount(coupon.getMinAmount());
            dto.setExpire_time(userCoupon.getExpireTime());

            double minAmount = coupon.getMinAmount() == null ? 0.0 : coupon.getMinAmount();
            if (price + 0.000001 >= minAmount) {
                dto.setUsable(true);
            } else {
                dto.setUsable(false);
                dto.setReason("满" + formatAmount(minAmount) + "元可用");
            }
            list.add(dto);
        }

        // 可用的放前面；同为可用时面额大的放前面
        list.sort((a, b) -> {
            boolean ua = Boolean.TRUE.equals(a.getUsable());
            boolean ub = Boolean.TRUE.equals(b.getUsable());
            if (ua != ub) return ua ? -1 : 1;
            double da = a.getDiscount_amount() == null ? 0.0 : a.getDiscount_amount();
            double db = b.getDiscount_amount() == null ? 0.0 : b.getDiscount_amount();
            return Double.compare(db, da);
        });
        payInfo.setCoupons(list);
        return payInfo;
    }

    /**
     * 支付：可选用一张优惠券抵扣，按实付金额累加消费金额并 1 元 = 1 积分发放积分
     * 整个方法加 @Transactional，避免支付成功但优惠券/积分状态不一致
     */
    @Override
    @Transactional
    public Result pay(Integer orderId, Integer userCouponId, HttpServletRequest request) {
        Result result = new Result();
        result.setSuccess(false);

        HttpSession session = request.getSession();
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null) {
            result.setMessage("请先登录");
            return result;
        }

        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getUserId() == null
                || !order.getUserId().equals(sessionUser.getId())) {
            result.setMessage("支付失败");
            return result;
        }
        if (order.getStatus() != null && order.getStatus() == 3) {
            result.setMessage("订单已取消，无法支付");
            return result;
        }
        if (order.getIsPay() != null && order.getIsPay() == 1) {
            result.setMessage("订单已支付，请勿重复支付");
            return result;
        }

        double payPrice = order.getPrice() == null ? 0.0 : order.getPrice();
        double couponDiscount = 0.0;

        // 选择了优惠券：校验归属、状态、有效期、使用门槛，然后原子核销
        if (userCouponId != null && userCouponId > 0) {
            UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
            if (userCoupon == null || userCoupon.getUserId() == null
                    || !userCoupon.getUserId().equals(sessionUser.getId())) {
                result.setMessage("优惠券不存在");
                return result;
            }
            if (userCoupon.getStatus() == null || userCoupon.getStatus() != 0) {
                result.setMessage("优惠券已使用或已过期");
                return result;
            }
            if (userCoupon.getExpireTime() != null && userCoupon.getExpireTime().isBefore(LocalDateTime.now())) {
                userCoupon.setStatus(2);
                userCouponMapper.updateById(userCoupon);
                result.setMessage("优惠券已过期");
                return result;
            }
            Coupon coupon = couponMapper.selectById(userCoupon.getCouponId());
            if (coupon == null) {
                result.setMessage("优惠券不存在");
                return result;
            }
            double minAmount = coupon.getMinAmount() == null ? 0.0 : coupon.getMinAmount();
            if (payPrice + 0.000001 < minAmount) {
                result.setMessage("订单金额未满" + formatAmount(minAmount) + "元，无法使用该优惠券");
                return result;
            }

            // 券面额最多抵扣到 0 元，不会出现负数实付
            double discount = coupon.getDiscountAmount() == null ? 0.0 : coupon.getDiscountAmount();
            if (discount > payPrice) discount = payPrice;

            // 条件更新核销优惠券：status=0 且未过期才会成功，防止同一张券被重复使用
            int used = userCouponMapper.useCoupon(userCouponId, sessionUser.getId());
            if (used == 0) {
                result.setMessage("优惠券已被使用或已过期");
                return result;
            }
            couponDiscount = discount;
            payPrice = Math.round((payPrice - discount) * 100.0) / 100.0;
        }

        // 条件更新订单：写入实付金额、使用的优惠券和抵扣金额
        int rows = orderMapper.markPaid(orderId, sessionUser.getId(), payPrice,
                (userCouponId != null && userCouponId > 0) ? userCouponId : null, couponDiscount);
        if (rows == 0) {
            // 订单状态已变化（可能被取消或已支付）：没有抛异常不会自动回滚，手动把刚核销的券恢复
            if (userCouponId != null && userCouponId > 0) {
                userCouponMapper.releaseCoupon(userCouponId, sessionUser.getId());
            }
            result.setMessage("支付失败，订单状态已变化");
            return result;
        }

        // 从数据库重新查询用户，按实付金额累加消费金额
        User user = userMapper.selectById(sessionUser.getId());
        user.setPrice(user.getPrice() + payPrice);
        userMapper.updateById(user);

        // 按实付金额向下取整发放积分
        int points = memberService.awardForOrder(user.getId(), orderId, payPrice);

        // 重新查询并写回 session，避免 session 中还是旧积分
        User fresh = userMapper.selectById(sessionUser.getId());
        session.setAttribute("user", fresh);

        result.setSuccess(true);
        StringBuilder message = new StringBuilder("支付成功");
        if (couponDiscount > 0) {
            message.append("，优惠券抵扣 ￥").append(formatMoney(couponDiscount));
        }
        if (points > 0) {
            message.append("，获得 ").append(points).append(" 积分");
        }
        result.setMessage(message.toString());
        return result;
    }

    /** 金额去掉多余的 0：30.00 -> 30，5.50 -> 5.5 */
    private String formatMoney(double value) {
        return new DecimalFormat("0.##").format(value);
    }

    /** 门槛提示用：与 formatMoney 相同规则 */
    private String formatAmount(double value) {
        return formatMoney(value);
    }

    /**
     * 取消订单：只允许取消当前用户自己的待支付订单
     */
    @Override
    public Result cancelOrder(Integer orderId, HttpServletRequest request) {
        Result result = new Result();
        result.setSuccess(false);

        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            result.setMessage("请先登录");
            return result;
        }

        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getUserId() == null
                || !order.getUserId().equals(user.getId())) {
            result.setMessage("订单不存在");
            return result;
        }

        // 条件更新：status=0 且 is_pay=0 且属于当前用户才会更新成功
        int rows = orderMapper.cancelOrder(orderId, user.getId());
        if (rows > 0) {
            result.setSuccess(true);
            result.setMessage("订单已取消");
        } else {
            result.setMessage("该订单不可取消");
        }
        return result;
    }

    /**
     * 订单列表（分页，可按状态筛选）
     */
    @Override
    public OrderDtoList orderlist(Integer status, Integer last_id, Integer row, HttpServletRequest request) {
        if (last_id == null) last_id = 0;
        if (row == null || row <= 0) row = 10;

        OrderDtoList orderDtoList = new OrderDtoList();
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            orderDtoList.setLast_id(0);
            orderDtoList.setList(new ArrayList<>());
            return orderDtoList;
        }

        // status 为 null 或负数时表示“全部”
        if (status != null && status < 0) status = null;

        List<Order> orders = orderMapper.selectPageByStatus(user.getId(), status, last_id, row);

        if (orders.size() == 0)
            orderDtoList.setLast_id(0);
        else
            orderDtoList.setLast_id(orders.get(orders.size() - 1).getId());

        List<OrderDto> orderDtos = OrderDto.entityToDtoList(orders);
        orderDtos.forEach(order -> {
            Integer foodId = orderFoodMapper.selectFoodIdById(order.getId());
            if (foodId != null) {
                Food food = foodMapper.selectById(foodId);
                if (food != null) {
                    order.setFirst_food_name(food.getName());
                }
            }
        });

        orderDtoList.setList(orderDtos);
        return orderDtoList;
    }

    /**
     * 消费记录（已支付订单）
     */
    @Override
    public OrderDtoList record(HttpServletRequest request) {
        OrderDtoList orderDtoList = new OrderDtoList();
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            orderDtoList.setList(new ArrayList<>());
            return orderDtoList;
        }

        List<Order> orders = orderMapper.selectByUserIdAndPayedOrderByIdDESC(user.getId());
        List<OrderDto> orderDtos = OrderDto.entityToDtoList(orders);
        orderDtoList.setList(orderDtos);
        return orderDtoList;
    }

    /**
     * 查询全部菜品，图片地址拼接 host
     */
    @Override
    public List<Food> selectAll() {
        List<Food> foods = this.list();
        for (int i = 0; i < foods.size(); i++) {
            foods.get(i).setImageUrl(host + "/" + foods.get(i).getImageUrl());
        }
        return foods;
    }

    /**
     * 把菜品实体列表转换成 DTO 列表：拼接图片地址、附带当前用户的收藏状态
     */
    private List<FoodDto> toDtoListWithFavorite(List<Food> foods, HttpServletRequest request) {
        Set<Integer> favoriteIds = getFavoriteFoodIds(request);
        List<FoodDto> list = new ArrayList<>();
        if (foods == null) return list;
        for (Food food : foods) {
            FoodDto dto = FoodDto.entityToDto(food);
            String imageUrl = food.getImageUrl();
            // 实体里存的是相对路径（如 images/1.jpg），返回给前端时拼接 host
            if (imageUrl != null && !imageUrl.startsWith("http")) {
                dto.setImage_url(host + "/" + imageUrl);
            }
            dto.setNumber(0);
            dto.setIs_favorite(favoriteIds.contains(food.getId()));
            list.add(dto);
        }
        return list;
    }

    /**
     * 获取当前登录用户收藏的菜品 id 集合（未登录时返回空集合）
     */
    private Set<Integer> getFavoriteFoodIds(HttpServletRequest request) {
        Set<Integer> set = new HashSet<>();
        if (request == null) return set;
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) return set;
        List<Integer> ids = favoriteMapper.selectFoodIdsByUserId(user.getId());
        if (ids != null) set.addAll(ids);
        return set;
    }
}
