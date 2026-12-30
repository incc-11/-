package com.weixin.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.gson.Gson;
import com.weixin.bean.Result;
import com.weixin.bean.WxSession;
import com.weixin.entity.Setting;
import com.weixin.entity.User;
import com.weixin.entity.dto.SettingDto;
import com.weixin.entity.dto.UserInfoDto;
import com.weixin.mapper.PointRecordMapper;
import com.weixin.mapper.SettingMapper;
import com.weixin.mapper.UserCouponMapper;
import com.weixin.mapper.UserMapper;
import com.weixin.service.IUserService;
import com.weixin.tool.HttpClientUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

/**
 * 用户服务实现类（登录、个人资料、头像上传、退出登录）
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private SettingMapper settingMapper;

    @Autowired
    private PointRecordMapper pointRecordMapper;

    @Autowired
    private UserCouponMapper userCouponMapper;

    @Value("${host}")
    private String host;

    /** 上传文件保存的根目录（相对项目运行目录） */
    @Value("${upload.path}")
    private String uploadPath;

    /**
     * 微信登录业务逻辑：
     * 1. 查询 setting 表，获取 appid、appsecret
     * 2. 携带 code 调用微信 jscode2session 接口，获取 openid
     * 3. 根据 openid 查询用户，不存在则创建新用户
     * 4. 将用户信息存入 session，标记为已登录
     */
    @Override
    public Result login(String code, HttpServletRequest request) {
        // 1. 查询配置，得到 appid、appsecret
        List<Setting> settingList = settingMapper.selectAll();
        SettingDto settingDto = SettingDto.toSettingDto(settingList, host);

        // 2. 调用微信接口获取 openid
        String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + settingDto.getAppid()
                + "&secret=" + settingDto.getAppsecret()
                + "&js_code=" + code
                + "&grant_type=authorization_code";

        String resultString = HttpClientUtils.get(url);

        Result result = new Result();
        result.setIsLogin(false);

        if (resultString == null) {
            return result;
        }

        // 3. 解析微信返回的数据，得到 openid
        Gson gson = new Gson();
        WxSession wxSession = gson.fromJson(resultString, WxSession.class);
        if (wxSession.getErrcode() != null && wxSession.getErrcode() != 0) {
            result.setMessage("微信登录失败：" + wxSession.getErrmsg());
            return result;
        }
        String openid = wxSession.getOpenid();

        // 4. 根据 openid 查询用户，不存在则创建
        if (openid != null && !openid.isEmpty()) {
            User user = userMapper.findByOpenid(openid);
            if (user == null) {
                user = new User();
                user.setOpenid(openid);
                user.setPrice(0.0);
                userMapper.insert(user);
                // 重新查询，拿到数据库默认值（nickname/avatar/points）
                user = userMapper.findByOpenid(openid);
            }

            // 5. 将用户存入 session，标记为已登录
            HttpSession session = request.getSession();
            session.setAttribute("user", user);
            result.setIsLogin(true);
        }
        return result;
    }

    /**
     * 当前登录用户信息：每次从数据库重新查询，避免 session 中的旧数据
     */
    @Override
    public UserInfoDto info(HttpServletRequest request) {
        UserInfoDto dto = new UserInfoDto();
        User user = currentUser(request);
        if (user == null) return dto;
        return buildUserInfo(user);
    }

    /**
     * 修改昵称和头像（头像为空时不修改原头像）
     */
    @Override
    public Result updateProfile(String nickname, String avatar, HttpServletRequest request) {
        Result result = new Result();
        result.setSuccess(false);

        User user = currentUser(request);
        if (user == null) {
            result.setMessage("请先登录");
            return result;
        }
        String nick = nickname == null ? "" : nickname.trim();
        if (nick.isEmpty()) {
            result.setMessage("昵称不能为空");
            return result;
        }
        if (nick.length() > 64) {
            nick = nick.substring(0, 64);
        }
        user.setNickname(nick);
        if (avatar != null && !avatar.trim().isEmpty()) {
            user.setAvatar(avatar.trim());
        }
        userMapper.updateById(user);
        // 刷新 session 中的用户对象
        request.getSession().setAttribute("user", userMapper.selectById(user.getId()));

        result.setSuccess(true);
        result.setMessage("保存成功");
        return result;
    }

    /**
     * 上传头像：保存到 uploadPath/avatar 目录，数据库只存相对路径
     */
    @Override
    public UserInfoDto uploadAvatar(MultipartFile file, HttpServletRequest request) {
        UserInfoDto dto = new UserInfoDto();
        User user = currentUser(request);
        if (user == null || file == null || file.isEmpty()) {
            return dto;
        }

        // 只允许常见图片格式
        String originalName = file.getOriginalFilename();
        String ext = ".jpg";
        if (originalName != null && originalName.lastIndexOf('.') >= 0) {
            ext = originalName.substring(originalName.lastIndexOf('.')).toLowerCase();
        }
        if (!ext.equals(".jpg") && !ext.equals(".jpeg") && !ext.equals(".png")
                && !ext.equals(".gif") && !ext.equals(".webp")) {
            return dto;
        }
        // 限制 5MB
        if (file.getSize() > 5 * 1024 * 1024) {
            return dto;
        }

        File dir = new File(uploadPath, "avatar");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        String fileName = UUID.randomUUID().toString().replace("-", "") + ext;
        File target = new File(dir.getAbsoluteFile(), fileName);
        try {
            file.transferTo(target);
        } catch (IOException e) {
            e.printStackTrace();
            return dto;
        }

        String relativePath = "uploads/avatar/" + fileName;
        user.setAvatar(relativePath);
        userMapper.updateById(user);
        // 刷新 session
        User fresh = userMapper.selectById(user.getId());
        request.getSession().setAttribute("user", fresh);

        dto.setId(fresh.getId());
        dto.setNickname(fresh.getNickname());
        dto.setAvatar(relativePath);
        dto.setAvatar_url(host + "/" + relativePath);
        dto.setPoints(fresh.getPoints());
        return dto;
    }

    /**
     * 退出登录：清除 session 中的 user
     */
    @Override
    public Result logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.removeAttribute("user");
        }
        Result result = new Result();
        result.setIsLogin(false);
        result.setSuccess(true);
        result.setMessage("已退出登录");
        return result;
    }

    /**
     * 从 session 取用户 id 后重新查询数据库（未登录返回 null）
     */
    private User currentUser(HttpServletRequest request) {
        if (request == null) return null;
        HttpSession session = request.getSession();
        User sessionUser = (User) session.getAttribute("user");
        if (sessionUser == null || sessionUser.getId() == null) return null;
        return userMapper.selectById(sessionUser.getId());
    }

    /**
     * 组装用户信息 DTO
     */
    private UserInfoDto buildUserInfo(User user) {
        UserInfoDto dto = new UserInfoDto();
        dto.setId(user.getId());
        dto.setNickname(user.getNickname());
        dto.setAvatar(user.getAvatar());
        if (user.getAvatar() != null && !user.getAvatar().isEmpty()) {
            dto.setAvatar_url(user.getAvatar().startsWith("http")
                    ? user.getAvatar() : host + "/" + user.getAvatar());
        } else {
            dto.setAvatar_url("");
        }
        dto.setPoints(user.getPoints() == null ? 0 : user.getPoints());
        dto.setPrice(user.getPrice());
        Integer earned = pointRecordMapper.sumEarned(user.getId());
        dto.setTotal_points(earned == null ? 0 : earned);
        dto.setCoupon_count(userCouponMapper.countAvailable(user.getId()));
        return dto;
    }
}
