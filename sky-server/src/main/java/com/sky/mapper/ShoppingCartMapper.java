package com.sky.mapper;

import com.sky.entity.ShoppingCart;
import org.apache.ibatis.annotations.*;

import java.util.List;


public interface ShoppingCartMapper {

    ShoppingCart findUserCartByDishIdOrSetmealId(ShoppingCart cart);


    @Update("update shopping_cart set number = #{number} where id = #{id}")
    void update(ShoppingCart dbCart);


    @Insert("insert into shopping_cart ( name, image, user_id, dish_id, setmeal_id, dish_flavor, number, amount, create_time) \n" +
            "values ( #{name},#{image},#{userId},#{dishId},#{setmealId},#{dishFlavor},#{number},#{amount},#{createTime}  )")
    void save(ShoppingCart cart);

    @Select("select  id, name, image, user_id, dish_id, setmeal_id, dish_flavor, number, amount, create_time\n" +
            "from  shopping_cart where user_id = #{userId}")
    List<ShoppingCart> listByUserId(Long userId);


    @Delete("delete from shopping_cart where user_id = #{userId} ")
    void deleteByUserId(Long userId);


    void insertBatch(List<ShoppingCart> shoppingCartList);
}
