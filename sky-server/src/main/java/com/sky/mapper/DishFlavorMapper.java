package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DishFlavorMapper {
    // 批量插入口味数据
    void insertBatch(List<DishFlavor> dishFlavors);

    // 根据菜品id删除关联的口味
    @Delete("delete from dish_flavor where dish_id = #{dishId}")
    void deleteByDish(Long dishId);

    // 根据多个菜品id批量删除口味数据（SQL 写在 XML 中）
    void deleteByDishIds(List<Long> dishIds);

    // 根据菜品id查询口味数据
    @Select("select * from dish_flavor where dish_id = #{dishId}")
    List<DishFlavor> getByDishId(Long dishId);
}