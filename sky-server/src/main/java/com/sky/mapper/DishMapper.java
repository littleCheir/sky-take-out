package com.sky.mapper;

import com.sky.entity.Dish;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DishMapper {

    /**
     * 根据分类id查询菜品数量
     * @param id
     * @return
     */
    @Select("select count(id) from sky_take_out.dish where category_id = #{id}")
    Integer countByCategoryId(Integer id);

}
