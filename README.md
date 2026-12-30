# 微信点餐小程序（美食屋）

课程期末大作业：在教材点餐案例的基础上扩展的微信小程序，包含**原生小程序端**、**Spring Boot 后端**与 **MySQL 数据库脚本**三部分。

## 功能

教材案例已有的基础功能：微信登录、首页（轮播图 / 分类导航 / 活动广告）、分类点餐与购物车（满减）、下单、支付、订单列表与详情、评价。

在此基础上新增的 6 项功能：

| 功能 | 说明 | 后端 |
| --- | --- | --- |
| 菜品搜索 | 关键词模糊搜索，可叠加分类、排序（默认 / 价格升 / 降）、价格上限筛选并分页，另有热门搜索词与搜索历史 | 有 |
| 菜品收藏 | 收藏 / 取消收藏、我的收藏列表，菜单页与搜索结果回显收藏状态 | 有 |
| 个人中心 | 查看与修改昵称、上传更换头像、消费记录、退出登录 | 有 |
| 订单取消 | 待支付订单可取消，条件更新保证只能取消本人的待支付订单 | 有 |
| 会员积分 | 支付成功后按实付金额 1 元 1 积分并记流水；积分概览、积分明细、积分兑换优惠券、我的优惠券 | 有 |
| 支付时优惠券抵扣 | 确认订单页列出可用券，支付时选择并核销，实付 = 原价 − 满减 − 券面额 | 有 |

其中「购物车全局共享（app.js）」「搜索历史本地缓存」为纯前端实现。

## 目录结构

```
backend/            Spring Boot 2.7.18 + MyBatis-Plus 3.5.3.2 + MySQL 8
  src/main/java/com/weixin/
    controller/     UserController、FoodController、FavoriteController、MemberController
    service/        6 个 Service 接口及 impl 实现
    mapper/         10 个 Mapper（MyBatis-Plus BaseMapper + 注解 SQL）
    entity/ dto/    实体与 DTO
  src/test/java/    FinalFeatureTests 接口集成测试
database/           MySQL 脚本
  weixin_base.sql             基础库与初始数据
  final_migration.sql         新增功能（搜索、收藏、积分、优惠券等）的建表与数据
  coupon_pay_migration.sql    支付优惠券抵扣相关字段
miniprogram-12/     原生微信小程序源码（pages / components / utils）
代码实现说明.md      各新增功能的实现思路、接口与代码位置说明
```

## 运行方式

1. **数据库**：MySQL 8 新建库 `weixin`，依次导入 `database/weixin_base.sql` → `database/final_migration.sql` → `database/coupon_pay_migration.sql`。
   > 脚本中 `appid`、`appsecret` 为占位值，请替换为自己的小程序 appid / appsecret（或导入后在 `setting` 表修改）。
2. **后端**：修改 `backend/src/main/resources/application.properties` 中的数据库地址、用户名与密码，然后执行 `mvn spring-boot:run`（默认端口 8080）。运行 `mvn test` 可执行接口集成测试。
3. **小程序**：用微信开发者工具导入 `miniprogram-12/`，将 `utils/config.js` 中的 `host` 改为后端地址，并在 `project.config.json` 中填写自己的 appid 后编译运行。
