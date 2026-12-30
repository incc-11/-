package com.weixin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weixin.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

/**
 * 用户表 Mapper
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {

    /**
     * 根据 openid 查询用户
     */
    @Select("select * from user where openid = #{openid}")
    User findByOpenid(@Param("openid") String openid);

    /**
     * 增加积分（原子更新，避免先查后改产生并发问题）
     */
    @Update("update user set points = points + #{points} where id = #{userId}")
    int addPoints(@Param("userId") Integer userId, @Param("points") Integer points);

    /**
     * 扣减积分：只有当前积分足够时才会更新成功，返回受影响行数（0 表示积分不足）
     */
    @Update("update user set points = points - #{points} where id = #{userId} and points >= #{points}")
    int deductPoints(@Param("userId") Integer userId, @Param("points") Integer points);
}
