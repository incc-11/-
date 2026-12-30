package com.weixin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weixin.entity.Setting;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 系统配置表 Mapper
 */
@Mapper
public interface SettingMapper extends BaseMapper<Setting> {

    /**
     * 查询全部配置记录
     */
    @Select("select * from setting")
    List<Setting> selectAll();
}
