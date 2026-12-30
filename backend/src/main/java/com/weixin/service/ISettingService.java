package com.weixin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.weixin.entity.Setting;
import com.weixin.entity.dto.SettingDto;

/**
 * 系统配置服务接口
 */
public interface ISettingService extends IService<Setting> {

    /**
     * 查询 setting 表中全部记录并转换为 DTO
     */
    SettingDto getSettingDto();
}
