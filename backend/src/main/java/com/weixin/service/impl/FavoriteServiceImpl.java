package com.weixin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.weixin.bean.FoodList;
import com.weixin.bean.Result;
import com.weixin.entity.Favorite;
import com.weixin.entity.Food;
import com.weixin.entity.User;
import com.weixin.entity.dto.FoodDto;
import com.weixin.mapper.FavoriteMapper;
import com.weixin.mapper.FoodMapper;
import com.weixin.service.IFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜品收藏服务实现类
 */
@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements IFavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private FoodMapper foodMapper;

    @Value("${host}")
    private String host;

    /**
     * 收藏 / 取消收藏：已收藏则删除记录，未收藏则插入记录
     * user_id 一律从 session 取，不接收前端传入
     */
    @Override
    public Result toggle(Integer foodId, HttpServletRequest request) {
        Result result = new Result();
        result.setSuccess(false);

        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            result.setMessage("请先登录");
            return result;
        }
        if (foodId == null) {
            result.setMessage("菜品不存在");
            return result;
        }

        Food food = foodMapper.selectById(foodId);
        if (food == null || food.getStatus() == null || food.getStatus() != 1) {
            result.setMessage("菜品不存在或已下架");
            return result;
        }

        Favorite existed = favoriteMapper.selectByUserAndFood(user.getId(), foodId);
        boolean favorite;
        String message;
        if (existed != null) {
            // 已收藏，取消收藏
            favoriteMapper.deleteByUserAndFood(user.getId(), foodId);
            favorite = false;
            message = "已取消收藏";
        } else {
            // 未收藏，新增收藏记录
            Favorite record = new Favorite();
            record.setUserId(user.getId());
            record.setFoodId(foodId);
            record.setCreateTime(LocalDateTime.now());
            favoriteMapper.insert(record);
            favorite = true;
            message = "收藏成功";
        }

        result.setSuccess(true);
        result.setIsFavorite(favorite);
        result.setMessage(message);
        return result;
    }

    /**
     * 当前登录用户收藏的菜品列表
     */
    @Override
    public FoodList list(HttpServletRequest request) {
        FoodList foodList = new FoodList();
        foodList.setTotal(0);
        foodList.setList(new ArrayList<>());

        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            return foodList;
        }

        List<Food> foods = favoriteMapper.selectFavoriteFoods(user.getId());
        List<FoodDto> list = new ArrayList<>();
        for (Food food : foods) {
            FoodDto dto = FoodDto.entityToDto(food);
            String imageUrl = food.getImageUrl();
            if (imageUrl != null && !imageUrl.startsWith("http")) {
                dto.setImage_url(host + "/" + imageUrl);
            }
            dto.setNumber(0);
            // 收藏页里的菜品全部是已收藏状态
            dto.setIs_favorite(true);
            list.add(dto);
        }
        foodList.setTotal(list.size());
        foodList.setList(list);
        return foodList;
    }
}
