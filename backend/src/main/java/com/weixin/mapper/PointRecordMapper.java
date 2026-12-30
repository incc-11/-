package com.weixin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weixin.entity.PointRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 积分流水表 Mapper
 */
@Mapper
public interface PointRecordMapper extends BaseMapper<PointRecord> {

    /** 分页查询某用户的积分流水，按时间倒序（id 越大越新） */
    @Select("select * from point_record where user_id = #{userId} " +
            "order by id desc limit #{offset}, #{size}")
    List<PointRecord> selectPage(@Param("userId") Integer userId,
                                 @Param("offset") Integer offset,
                                 @Param("size") Integer size);

    /** 某用户的积分流水总条数 */
    @Select("select count(*) from point_record where user_id = #{userId}")
    int countByUserId(@Param("userId") Integer userId);

    /** 某用户累计获得的积分（所有正数流水之和） */
    @Select("select ifnull(sum(points), 0) from point_record where user_id = #{userId} and points > 0")
    Integer sumEarned(@Param("userId") Integer userId);
}
