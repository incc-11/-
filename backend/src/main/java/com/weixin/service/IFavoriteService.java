package com.weixin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.weixin.bean.FoodList;
import com.weixin.bean.Result;
import com.weixin.entity.Favorite;

import javax.servlet.http.HttpServletRequest;

/**
 * 菜品收藏服务接口
 */
public interface IFavoriteService extends IService<Favorite> {

    /** 收藏或取消收藏，返回最新收藏状态 */
    Result toggle(Integer foodId, HttpServletRequest request);

    /** 当前登录用户收藏的菜品列表 */
    FoodList list(HttpServletRequest request);
}
