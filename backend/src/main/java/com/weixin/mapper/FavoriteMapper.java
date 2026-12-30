package com.weixin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weixin.entity.Favorite;
import com.weixin.entity.Food;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜品收藏表 Mapper
 */
@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {

    /** 查询某个用户对某个菜品的收藏记录，没有则返回 null */
    @Select("select * from favorite where user_id = #{userId} and food_id = #{foodId}")
    Favorite selectByUserAndFood(@Param("userId") Integer userId, @Param("foodId") Integer foodId);

    /** 查询某个用户收藏的全部菜品 id（用于给菜品列表标记 is_favorite） */
    @Select("select food_id from favorite where user_id = #{userId}")
    List<Integer> selectFoodIdsByUserId(@Param("userId") Integer userId);

    /** 取消收藏，返回受影响行数 */
    @Delete("delete from favorite where user_id = #{userId} and food_id = #{foodId}")
    int deleteByUserAndFood(@Param("userId") Integer userId, @Param("foodId") Integer foodId);

    /** 连表查询某个用户收藏的菜品，按收藏时间倒序（只查上架菜品） */
    @Select("select f.* from favorite fav " +
            "join food f on f.id = fav.food_id " +
            "where fav.user_id = #{userId} and f.status = 1 " +
            "order by fav.create_time desc, fav.id desc")
    List<Food> selectFavoriteFoods(@Param("userId") Integer userId);
}
