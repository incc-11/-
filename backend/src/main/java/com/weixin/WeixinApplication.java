package com.weixin;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 点餐微信小程序后端启动类
 * @MapperScan：扫描 mapper 接口，支持 MyBatis 对 mapper 的扫描
 */
@SpringBootApplication
@MapperScan("com.weixin.mapper")
public class WeixinApplication {

    public static void main(String[] args) {
        SpringApplication.run(WeixinApplication.class, args);
        System.out.println("点餐小程序后端项目启动成功！");
    }
}
