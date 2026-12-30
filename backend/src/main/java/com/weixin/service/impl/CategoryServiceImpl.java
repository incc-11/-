package com.weixin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.weixin.entity.Category;
import com.weixin.mapper.CategoryMapper;
import com.weixin.service.ICategoryService;
import org.springframework.stereotype.Service;

/**
 * 分类服务实现类
 */
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements ICategoryService {
}
