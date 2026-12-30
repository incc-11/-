package com.weixin.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Paths;

/**
 * 静态资源（图片）映射配置
 * 1. 菜品图片等放在 classpath:/static/ 下（src/main/resources/static）
 * 2. 用户上传的头像保存在项目运行目录下的 uploads/ 文件夹，
 *    通过 /uploads/** 映射访问
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // /static/**  -> classpath:/static/
        // 例如 /static/uploads/default/banner_1.png -> src/main/resources/static/uploads/default/banner_1.png
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/");

        // /images/**  -> classpath:/static/uploads/images/
        // 例如 /images/1.jpg -> src/main/resources/static/uploads/images/1.jpg
        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/static/uploads/images/");

        // /uploads/** -> 本地上传目录（file: 开头表示磁盘路径）
        // 例如 /uploads/avatar/xxx.jpg -> <项目运行目录>/uploads/avatar/xxx.jpg
        String location = Paths.get(uploadPath).toAbsolutePath().toUri().toString();
        if (!location.endsWith("/")) {
            location = location + "/";
        }
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(location);
    }
}
