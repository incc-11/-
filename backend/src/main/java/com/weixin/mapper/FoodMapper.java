package com.weixin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.weixin.entity.Food;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 菜品表 Mapper
 */
@Mapper
public interface FoodMapper extends BaseMapper<Food> {

    @Select("<script>" +
            "select * from food where status=#{status} AND id in " +
            " <foreach item='item' index='index' collection='ids' open='(' separator=',' close=')'> " +
            "  #{item} " +
            " </foreach> " +
            "</script>")
    List<Food> selectByIdsAndStatus(@Param("ids") List<Integer> ids, @Param("status") Integer status);

    /**
     * 搜索菜品列表（动态拼接关键字、分类、价格上限、排序和分页）
     * 参考 selectByIdsAndStatus 的 script 动态 SQL 写法
     */
    @Select("<script>" +
            "select * from food where status = 1 " +
            "<if test=\"keyword != null and keyword != ''\"> and name like concat('%', #{keyword}, '%') </if>" +
            "<if test='categoryId != null and categoryId &gt; 0'> and category_id = #{categoryId} </if>" +
            "<if test='maxPrice != null and maxPrice &gt; 0'> and price &lt;= #{maxPrice} </if>" +
            " order by " +
            "<choose>" +
            "<when test=\"sort != null and sort == 'price_asc'\">price asc, id asc</when>" +
            "<when test=\"sort != null and sort == 'price_desc'\">price desc, id asc</when>" +
            "<otherwise>id asc</otherwise>" +
            "</choose>" +
            " limit #{offset}, #{size}" +
            "</script>")
    List<Food> searchList(@Param("keyword") String keyword,
                          @Param("categoryId") Integer categoryId,
                          @Param("sort") String sort,
                          @Param("maxPrice") Double maxPrice,
                          @Param("offset") Integer offset,
                          @Param("size") Integer size);

    /**
     * 搜索符合条件的菜品总数（条件与 searchList 保持一致）
     * 作用：连同当前页列表一起返回，前端用 total 判断是否还有下一页、显示“共找到 N 个”
     */
    @Select("<script>" +
            "select count(*) from food where status = 1 " +
            "<if test=\"keyword != null and keyword != ''\"> and name like concat('%', #{keyword}, '%') </if>" +
            "<if test='categoryId != null and categoryId &gt; 0'> and category_id = #{categoryId} </if>" +
            "<if test='maxPrice != null and maxPrice &gt; 0'> and price &lt;= #{maxPrice} </if>" +
            "</script>")
    int countSearch(@Param("keyword") String keyword,
                    @Param("categoryId") Integer categoryId,
                    @Param("maxPrice") Double maxPrice);
}
