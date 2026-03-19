package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;


public interface DishFlavorMapper {


    /**
     *  菜品口味批量保存：
     *
     *  动态sql --> xml
     * @param flavors
     */
    void batchSave(List<DishFlavor> flavors);

    void deleteByDishIds(List<Long> ids);


    @Delete(" delete from dish_flavor  where dish_id  = #{dishId}")
    void deleteByDishId(Long dishId);


    /**
     * 根据菜品id查询对应的口味数据
     * @param dishId
     * @return
     */
    @Select("select * from dish_flavor where dish_id = #{dishId}")
    List<DishFlavor> getByDishId(Long dishId);
}
