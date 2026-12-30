package com.weixin.bean;

import com.weixin.entity.dto.FoodDto;
import lombok.Data;

import java.util.List;

/**
 * 菜品列表返回数据（搜索页、收藏页共用）
 */
@Data
public class FoodList {

    /** 符合条件的菜品总数（用于判断是否还有下一页） */
    private Integer total;

    /** 当前页菜品列表 */
    private List<FoodDto> list;
}
