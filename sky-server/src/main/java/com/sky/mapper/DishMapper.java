package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.anno.MyAutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;


public interface DishMapper {


    /**
     * 根据分类id查询菜品数量
     *
     * @param categoryId
     * @return
     */
    @Select("select count(id) from dish where category_id = #{categoryId}")
    Integer countByCategoryId(Long categoryId);

    /**
     *  保存菜品表数据
     * @param dish
     */
    //  @Options 主键返回
    @Options(useGeneratedKeys = true,keyProperty = "id")
    @MyAutoFill(OperationType.INSERT)
    @Insert("insert into dish(name, category_id, price, image, description, status, create_time, update_time, create_user, update_user) \n" +
            "values ( #{name}, #{categoryId},#{price},#{image},#{description},#{status},#{createTime},#{updateTime},#{createUser},#{updateUser})")
    void save(Dish dish);


    /**
     *  菜品分页查询：
     *
     *  先演示一下，单表查询
     *  再改造为 多表联查，并且做动态sql
     *
     * @param pageQueryDTO
     * @return
     */
//    @Select("select * from dish")
    Page<DishVO> page(DishPageQueryDTO pageQueryDTO);


    /**
     *  根据ids查询起售菜品的数量
     * @param ids
     * @return
     */
    Integer countWithEnableStatus(List<Long> ids);


    /**
     *  菜品批量删除
     * @param ids
     */
    void deleteByIds(List<Long> ids);


    /**
     * 动态条件查询菜品
     * @param dish
     * @return
     */
    List<Dish> list(Dish dish);



    /**
     * 根据套餐id查询菜品
     * @param setmealId
     * @return
     */
    @Select("select a.* from dish a left join setmeal_dish b on a.id = b.dish_id where b.setmeal_id = #{setmealId}")
    List<Dish> getBySetmealId(Long setmealId);


    @Select("select * " +
            " from dish where id = #{id}")
    Dish findById(Long id);



    /**
     * 根据id动态修改菜品数据
     *
     * @param dish
     */
    @MyAutoFill(value = OperationType.UPDATE)
    void update(Dish dish);



    /**
     * 根据条件统计菜品数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);



}
