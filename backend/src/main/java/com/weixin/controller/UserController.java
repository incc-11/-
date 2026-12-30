package com.weixin.controller;

import com.weixin.bean.Param;
import com.weixin.bean.Result;
import com.weixin.entity.dto.UserInfoDto;
import com.weixin.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * 用户控制器
 */
@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private IUserService userService;

    /**
     * 微信登录
     * @param param 前端传过来的数据（js_code）
     */
    @GetMapping("/login")
    public Result login(Param param, HttpServletRequest request) {
        Result result = new Result();
        try {
            result = userService.login(param.getJs_code(), request);
        } catch (Exception e) {
            result.setIsLogin(false);
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 检查是否是已登录状态
     */
    @GetMapping("/checkLogin")
    public Result checkLogin(HttpServletRequest request) {
        Result result = new Result();
        HttpSession session = request.getSession();

        // 如果已登录，则 session 中存放有 user
        if (session.getAttribute("user") == null)
            result.setIsLogin(false);
        else
            result.setIsLogin(true);

        return result;
    }

    /**
     * 当前登录用户信息（昵称、头像、积分）
     */
    @GetMapping("/info")
    public UserInfoDto info(HttpServletRequest request) {
        try {
            return userService.info(request);
        } catch (Exception e) {
            e.printStackTrace();
            return new UserInfoDto();
        }
    }

    /**
     * 保存昵称和头像
     */
    @PostMapping("/updateProfile")
    public Result updateProfile(@RequestBody Param param, HttpServletRequest request) {
        Result result = new Result();
        try {
            result = userService.updateProfile(param.getNickname(), param.getAvatar(), request);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

    /**
     * 上传头像（multipart/form-data，字段名 avatarFile），返回最新头像地址
     */
    @PostMapping("/uploadAvatar")
    public UserInfoDto uploadAvatar(@RequestParam("avatarFile") MultipartFile file,
                                    HttpServletRequest request) {
        try {
            return userService.uploadAvatar(file, request);
        } catch (Exception e) {
            e.printStackTrace();
            return new UserInfoDto();
        }
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Result logout(HttpServletRequest request) {
        try {
            return userService.logout(request);
        } catch (Exception e) {
            e.printStackTrace();
            Result result = new Result();
            result.setIsLogin(false);
            return result;
        }
    }
}
