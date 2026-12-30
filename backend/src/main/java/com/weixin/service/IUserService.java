package com.weixin.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.weixin.bean.Result;
import com.weixin.entity.User;
import com.weixin.entity.dto.UserInfoDto;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户服务接口
 */
public interface IUserService extends IService<User> {

    /**
     * 微信登录
     * @param code    微信临时凭证 js_code
     * @param request 请求（用于获取 session）
     */
    Result login(String code, HttpServletRequest request);

    /** 当前登录用户信息（昵称、头像、积分等） */
    UserInfoDto info(HttpServletRequest request);

    /** 修改昵称和头像 */
    Result updateProfile(String nickname, String avatar, HttpServletRequest request);

    /** 上传头像文件，返回最新头像地址 */
    UserInfoDto uploadAvatar(MultipartFile file, HttpServletRequest request);

    /** 退出登录（清除 session 中的 user） */
    Result logout(HttpServletRequest request);
}
