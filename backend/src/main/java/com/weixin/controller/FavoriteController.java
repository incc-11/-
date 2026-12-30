package com.weixin.controller;

import com.weixin.bean.FoodList;
import com.weixin.bean.Param;
import com.weixin.bean.Result;
import com.weixin.service.IFavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import java.util.ArrayList;

/**
 * 菜品收藏控制器
 */
@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    @Autowired
    private IFavoriteService favoriteService;

    /**
     * 收藏 / 取消收藏，返回最新收藏状态
     */
    @PostMapping("/toggle")
    public Result toggle(@RequestBody Param param, HttpServletRequest request) {
        Result result = new Result();
        try {
            result = favoriteService.toggle(param.getFoodId(), request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 当前登录用户的收藏列表
     */
    @GetMapping("/list")
    public FoodList list(HttpServletRequest request) {
        FoodList foodList = new FoodList();
        try {
            foodList = favoriteService.list(request);
        } catch (Exception e) {
            e.printStackTrace();
            foodList.setTotal(0);
            foodList.setList(new ArrayList<>());
        }
        return foodList;
    }
}
