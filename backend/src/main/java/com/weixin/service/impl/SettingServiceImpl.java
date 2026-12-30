package com.weixin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.weixin.entity.Setting;
import com.weixin.entity.dto.SettingDto;
import com.weixin.mapper.SettingMapper;
import com.weixin.service.ISettingService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统配置服务实现类
 */
@Service
public class SettingServiceImpl extends ServiceImpl<SettingMapper, Setting> implements ISettingService {

    @Value("${host}")
    private String host;

    @Override
    public SettingDto getSettingDto() {
        // list() 为 MyBatis-Plus 扩展的方法，表示查询 setting 表的全部记录
        List<Setting> settings = this.list();
        return SettingDto.toSettingDto(settings, host);
    }
}
