package com.weixin;

import com.weixin.entity.PointRecord;
import com.weixin.entity.Coupon;
import com.weixin.entity.Order;
import com.weixin.entity.User;
import com.weixin.entity.UserCoupon;
import com.weixin.mapper.CouponMapper;
import com.weixin.mapper.OrderMapper;
import com.weixin.mapper.PointRecordMapper;
import com.weixin.mapper.UserCouponMapper;
import com.weixin.mapper.UserMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 期末大作业五个扩展功能的接口集成测试
 * 说明：每个测试方法都加了 @Transactional，测试结束后数据库改动会自动回滚，
 * 不会污染真实的 weixin 库数据。
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class FinalFeatureTests {

    /** 测试使用的用户 id（weixin 库中已有 id=1 的用户和大量订单） */
    private static final int USER_ID = 1;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private PointRecordMapper pointRecordMapper;
    @Autowired
    private CouponMapper couponMapper;
    @Autowired
    private UserCouponMapper userCouponMapper;

    /** 构造一个已登录用户的 session（session 中只需要 user.id） */
    private MockHttpSession loginSession() {
        MockHttpSession session = new MockHttpSession();
        User user = new User();
        user.setId(USER_ID);
        session.setAttribute("user", user);
        return session;
    }

    @Test
    public void 搜索菜品_关键字分类排序分页() throws Exception {
        MockHttpSession session = loginSession();

        // 关键字模糊搜索
        mockMvc.perform(get("/food/search").param("keyword", "奶茶").param("page", "1").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", greaterThan(0)))
                .andExpect(jsonPath("$.list[0].name").exists())
                .andExpect(jsonPath("$.list[0].image_url", startsWith("http")))
                .andExpect(jsonPath("$.list[0].is_favorite").exists());

        // 按分类筛选（分类 5 = 醇香奶茶）
        mockMvc.perform(get("/food/search").param("categoryId", "5").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", greaterThan(0)))
                .andExpect(jsonPath("$.list[*].category_id", org.hamcrest.Matchers.everyItem(
                        org.hamcrest.Matchers.is(5))));

        // 价格升序 + 价格上限 15：第一条价格应不高于第二条，且都不超过 15
        mockMvc.perform(get("/food/search").param("sort", "price_asc").param("maxPrice", "15")
                        .param("page", "1").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.list[0].price").exists())
                .andExpect(jsonPath("$.list[0].price").value(org.hamcrest.Matchers.lessThanOrEqualTo(15.0)));

        // 价格降序：第一条价格应不低于第二条
        String descBody = mockMvc.perform(get("/food/search").param("sort", "price_desc")
                        .param("page", "1").session(session))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        com.google.gson.JsonArray descList = com.google.gson.JsonParser.parseString(descBody)
                .getAsJsonObject().getAsJsonArray("list");
        assertTrue(descList.size() >= 2);
        double firstPrice = descList.get(0).getAsJsonObject().get("price").getAsDouble();
        double secondPrice = descList.get(1).getAsJsonObject().get("price").getAsDouble();
        assertTrue(firstPrice >= secondPrice);

        // 空关键字 + 关键词 no match
        mockMvc.perform(get("/food/search").param("keyword", "不存在的菜品名xyz").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0))
                .andExpect(jsonPath("$.list", hasSize(0)));
    }

    @Test
    public void 热门搜索词与菜品分类() throws Exception {
        mockMvc.perform(get("/food/hotSearch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$[0]").exists());

        mockMvc.perform(get("/food/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThan(0))));
    }

    @Test
    public void 菜单列表包含收藏标记() throws Exception {
        mockMvc.perform(get("/food/list").session(loginSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.list[0].food[0].is_favorite").exists());
    }

    @Test
    public void 收藏切换与收藏列表() throws Exception {
        MockHttpSession session = loginSession();

        // 第一次点击 -> 收藏成功
        mockMvc.perform(post("/favorite/toggle").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"foodId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.isFavorite").value(true));

        mockMvc.perform(get("/favorite/list").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", greaterThan(0)))
                .andExpect(jsonPath("$.list[0].id").value(1))
                .andExpect(jsonPath("$.list[0].is_favorite").value(true));

        // 再点一次 -> 取消收藏
        mockMvc.perform(post("/favorite/toggle").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"foodId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.isFavorite").value(false));

        // 未登录时不能收藏
        mockMvc.perform(post("/favorite/toggle")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"foodId\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    public void 用户信息与修改昵称() throws Exception {
        MockHttpSession session = loginSession();

        mockMvc.perform(get("/user/info").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(USER_ID))
                .andExpect(jsonPath("$.points").exists());

        mockMvc.perform(post("/user/updateProfile").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nickname\":\"测试昵称\",\"avatar\":\"\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/user/info").session(session))
                .andExpect(jsonPath("$.nickname").value("测试昵称"));

        // 空昵称不允许保存
        mockMvc.perform(post("/user/updateProfile").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"nickname\":\"  \"}"))
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    public void 上传头像() throws Exception {
        MockHttpSession session = loginSession();
        MockMultipartFile file = new MockMultipartFile("avatarFile", "test.png",
                "image/png", new byte[]{(byte) 137, 80, 78, 71, 1, 2, 3});

        String body = mockMvc.perform(multipart("/user/uploadAvatar").file(file).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.avatar_url", startsWith("http")))
                .andReturn().getResponse().getContentAsString();
        // 清理测试生成的头像文件
        int start = body.indexOf("uploads/avatar/");
        if (start >= 0) {
            int end = body.indexOf('"', start);
            File created = new File(body.substring(start, end));
            if (created.exists()) created.delete();
        }
        // 数据库中的头像字段已保存
        mockMvc.perform(get("/user/info").session(session))
                .andExpect(jsonPath("$.avatar", startsWith("uploads/avatar/")));
    }

    @Test
    public void 订单取消_仅本人待支付订单可取消() throws Exception {
        MockHttpSession session = loginSession();

        // 新建一笔待支付订单用于测试
        Order order = new Order();
        order.setUserId(USER_ID);
        order.setPrice(20.0);
        order.setNumber(1);
        order.setComment("");
        order.setStatus(0);
        order.setIsPay(0);
        orderMapper.insert(order);
        Integer orderId = order.getId();
        assertNotNull(orderId);

        // 取消成功
        mockMvc.perform(post("/food/cancelOrder").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"id\":" + orderId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("订单已取消"));

        Order cancelled = orderMapper.selectById(orderId);
        assertEquals(3, cancelled.getStatus());
        assertNotNull(cancelled.getCancelTime());

        // 重复取消失败
        mockMvc.perform(post("/food/cancelOrder").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"id\":" + orderId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("该订单不可取消"));

        // 已支付订单不可取消（id=29 是历史已支付订单）
        mockMvc.perform(post("/food/cancelOrder").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"id\":29}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("该订单不可取消"));
    }

    @Test
    public void 订单列表按状态筛选() throws Exception {
        mockMvc.perform(get("/food/orderlist").param("status", "1")
                        .param("last_id", "0").param("row", "10").session(loginSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.list[0].status").value(1))
                .andExpect(jsonPath("$.list[0].status_text").value("已支付"))
                // 订单编号、取餐码要在列表中生成，不能为 null
                .andExpect(jsonPath("$.list[0].sn").isNotEmpty())
                .andExpect(jsonPath("$.list[0].code").isNotEmpty());

        mockMvc.perform(get("/food/orderlist").param("status", "-1")
                        .param("last_id", "0").param("row", "10").session(loginSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.list", hasSize(greaterThan(0))));

        // 消费记录（我的页）同样要带订单编号
        mockMvc.perform(get("/food/record").session(loginSession()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.list", hasSize(greaterThan(0))))
                .andExpect(jsonPath("$.list[0].sn").isNotEmpty());
    }

    @Test
    public void 支付成功发放积分并写流水() throws Exception {
        MockHttpSession session = loginSession();

        // 先充值一笔积分，便于计算差值（测试结束会回滚）
        userMapper.addPoints(USER_ID, 100);
        int pointsBefore = userMapper.selectById(USER_ID).getPoints();

        // 新建一笔待支付订单，金额 23.60 元，预期获得 23 积分
        Order order = new Order();
        order.setUserId(USER_ID);
        order.setPrice(23.60);
        order.setNumber(1);
        order.setComment("");
        order.setStatus(0);
        order.setIsPay(0);
        orderMapper.insert(order);
        Integer orderId = order.getId();

        mockMvc.perform(post("/food/pay").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"id\":" + orderId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("支付成功，获得 23 积分"));

        // 用户积分增加 23
        assertEquals(pointsBefore + 23, userMapper.selectById(USER_ID).getPoints());
        // 订单状态变为已支付、status=1
        Order paid = orderMapper.selectById(orderId);
        assertEquals(1, paid.getIsPay());
        assertEquals(1, paid.getStatus());
        assertNotNull(paid.getPayTime());
        // 写入积分流水
        List<PointRecord> records = pointRecordMapper.selectPage(USER_ID, 0, 5);
        PointRecord latest = records.get(0);
        assertEquals(23, latest.getPoints());
        assertEquals("pay", latest.getType());
        assertEquals(orderId, latest.getOrderId());

        // 重复支付失败且不重复发积分
        mockMvc.perform(post("/food/pay").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"id\":" + orderId + "}"))
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("订单已支付，请勿重复支付"));
        assertEquals(pointsBefore + 23, userMapper.selectById(USER_ID).getPoints());
    }

    @Test
    public void 积分兑换优惠券与积分不足提示() throws Exception {
        MockHttpSession session = loginSession();

        // 准备积分：先加到 150，足以兑换 100 积分的 5 元券
        User user = userMapper.selectById(USER_ID);
        int need = 150 - (user.getPoints() == null ? 0 : user.getPoints());
        if (need > 0) userMapper.addPoints(USER_ID, need);

        Coupon coupon = couponMapper.selectList(null).stream()
                .filter(c -> c.getCostPoints() == 100).findFirst().orElse(null);
        assertNotNull(coupon);
        Integer couponId = coupon.getId();

        mockMvc.perform(get("/member/coupons").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].can_exchange").exists());

        mockMvc.perform(post("/member/exchange").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"couponId\":" + couponId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        assertEquals(50, userMapper.selectById(USER_ID).getPoints());

        mockMvc.perform(get("/member/myCoupons").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("5元优惠券"))
                .andExpect(jsonPath("$[0].status").value(0))
                .andExpect(jsonPath("$[0].status_text").value("未使用"))
                .andExpect(jsonPath("$[0].expire_time").exists());

        mockMvc.perform(get("/member/records").param("page", "1").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", greaterThan(0)))
                .andExpect(jsonPath("$.list[0].points").value(-100))
                .andExpect(jsonPath("$.list[0].type").value("exchange"));

        // 再兑换一次，积分不足
        mockMvc.perform(post("/member/exchange").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"couponId\":" + couponId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("积分不足，兑换失败"));
        assertEquals(50, userMapper.selectById(USER_ID).getPoints());
    }

    /** 给测试用户发一张 5 元券（满 30 可用），返回 user_coupon 记录（测试结束回滚） */
    private UserCoupon giveFiveYuanCoupon() {
        Coupon coupon = couponMapper.selectList(null).stream()
                .filter(c -> c.getDiscountAmount() != null && c.getDiscountAmount() == 5.0)
                .findFirst().orElse(null);
        assertNotNull(coupon);
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(USER_ID);
        userCoupon.setCouponId(coupon.getId());
        userCoupon.setStatus(0);
        userCoupon.setExchangeTime(LocalDateTime.now());
        userCoupon.setExpireTime(LocalDateTime.now().plusDays(30));
        userCouponMapper.insert(userCoupon);
        assertNotNull(userCoupon.getId());
        return userCoupon;
    }

    @Test
    public void 支付使用优惠券抵扣并标记已使用() throws Exception {
        MockHttpSession session = loginSession();
        UserCoupon userCoupon = giveFiveYuanCoupon();

        // 40 元待支付订单（满足满 30 元门槛）
        Order order = new Order();
        order.setUserId(USER_ID);
        order.setPrice(40.0);
        order.setNumber(1);
        order.setComment("");
        order.setStatus(0);
        order.setIsPay(0);
        orderMapper.insert(order);
        Integer orderId = order.getId();

        // 支付信息：能看到这张券且可用
        mockMvc.perform(get("/food/payInfo").param("orderId", String.valueOf(orderId)).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.order_id").value(orderId))
                .andExpect(jsonPath("$.price").value(40.0))
                .andExpect(jsonPath("$.coupons[0].id").value(userCoupon.getId()))
                .andExpect(jsonPath("$.coupons[0].name").value("5元优惠券"))
                .andExpect(jsonPath("$.coupons[0].usable").value(true));

        // 带券支付：实付 35 元，按实付金额发 35 积分
        mockMvc.perform(post("/food/pay").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + orderId + ",\"userCouponId\":" + userCoupon.getId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("支付成功，优惠券抵扣 ￥5，获得 35 积分"));

        Order paid = orderMapper.selectById(orderId);
        assertEquals(1, paid.getIsPay());
        assertEquals(1, paid.getStatus());
        assertEquals(35.0, paid.getPrice(), 0.001);
        assertEquals(5.0, paid.getCouponDiscount(), 0.001);
        assertEquals(userCoupon.getId(), paid.getUserCouponId());

        // 优惠券变为已使用并记录使用时间
        UserCoupon used = userCouponMapper.selectById(userCoupon.getId());
        assertEquals(1, used.getStatus());
        assertNotNull(used.getUseTime());

        // 积分流水按实付 35 发放
        PointRecord latest = pointRecordMapper.selectPage(USER_ID, 0, 1).get(0);
        assertEquals(35, latest.getPoints());
        assertEquals(orderId, latest.getOrderId());

        // 订单详情返回优惠券抵扣信息和券名称
        mockMvc.perform(post("/food/getOrderById").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"id\":" + orderId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.price").value(35.0))
                .andExpect(jsonPath("$.coupon_discount").value(5.0))
                .andExpect(jsonPath("$.coupon_name").value("5元优惠券"));

        // 同一张券不能再次使用（已支付订单也走不到核销，这里再验证状态校验）
        Order another = new Order();
        another.setUserId(USER_ID);
        another.setPrice(50.0);
        another.setNumber(1);
        another.setComment("");
        another.setStatus(0);
        another.setIsPay(0);
        orderMapper.insert(another);
        mockMvc.perform(post("/food/pay").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + another.getId() + ",\"userCouponId\":" + userCoupon.getId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("优惠券已使用或已过期"));
    }

    @Test
    public void 优惠券未满使用门槛不能抵扣() throws Exception {
        MockHttpSession session = loginSession();
        UserCoupon userCoupon = giveFiveYuanCoupon();

        // 20 元待支付订单（未满 30 元门槛）
        Order order = new Order();
        order.setUserId(USER_ID);
        order.setPrice(20.0);
        order.setNumber(1);
        order.setComment("");
        order.setStatus(0);
        order.setIsPay(0);
        orderMapper.insert(order);
        Integer orderId = order.getId();

        // 支付信息：券存在但标记为不可用并给出原因
        mockMvc.perform(get("/food/payInfo").param("orderId", String.valueOf(orderId)).session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.coupons[0].id").value(userCoupon.getId()))
                .andExpect(jsonPath("$.coupons[0].usable").value(false))
                .andExpect(jsonPath("$.coupons[0].reason").value("满30元可用"));

        // 强行带券支付被拒绝，订单和优惠券状态都不变
        mockMvc.perform(post("/food/pay").session(session)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + orderId + ",\"userCouponId\":" + userCoupon.getId() + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("订单金额未满30元，无法使用该优惠券"));
        Order unchanged = orderMapper.selectById(orderId);
        assertEquals(0, unchanged.getIsPay());
        assertEquals(20.0, unchanged.getPrice(), 0.001);
        assertEquals(0, userCouponMapper.selectById(userCoupon.getId()).getStatus());

        // 不使用优惠券按原价支付仍然正常
        mockMvc.perform(post("/food/pay").session(session)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"id\":" + orderId + "}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("支付成功，获得 20 积分"));
        assertEquals(20.0, orderMapper.selectById(orderId).getPrice(), 0.001);
        assertEquals(0, userCouponMapper.selectById(userCoupon.getId()).getStatus());
    }

    @Test
    public void 会员信息与退出登录() throws Exception {
        MockHttpSession session = loginSession();

        mockMvc.perform(get("/member/info").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(USER_ID))
                .andExpect(jsonPath("$.total_points").exists())
                .andExpect(jsonPath("$.coupon_count").exists());

        mockMvc.perform(post("/user/logout").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.isLogin").value(false));

        // 退出后 session 中没有 user，/user/info 返回空对象
        mockMvc.perform(get("/user/info").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").doesNotExist());
        assertTrue(true);
    }
}
