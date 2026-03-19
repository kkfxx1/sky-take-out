package com.sky.service.impl;

import com.sky.context.BaseContext;
import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.ShoppingCart;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.ShoppingCartMapper;
import com.sky.service.ShoppingCartService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShoppingCartServiceImpl implements ShoppingCartService {

    @Autowired
    private ShoppingCartMapper shoppingCartMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 添加购物车：
     *
     * 业务规则：
     *      1. 每个用户的购物车数据需要关联用户id和菜品id/套餐id
     *      2. 先根据用户id + 菜品id/套餐id，查询数据库购物车数据
     *      3. 如果该购物车中的商品信息如果存在， 就修改number + 1;
     *      4. 如果不存在，就新增insert数据
     *
     * @param shoppingCartDTO
     */
    @Override
    public void add(ShoppingCartDTO shoppingCartDTO) {

        //  1. 每个用户的购物车数据需要关联用户id和菜品id/套餐id
        Long userId = BaseContext.getCurrentId();

        ShoppingCart cart = new ShoppingCart();
        BeanUtils.copyProperties(shoppingCartDTO,cart);
        cart.setUserId(userId);

        //  2. 先根据用户id + 菜品id/套餐id，查询数据库购物车数据
        ShoppingCart dbCart = shoppingCartMapper.findUserCartByDishIdOrSetmealId(cart);

        //  3. 如果该购物车中的商品信息如果存在， 就修改number + 1;
        if (dbCart != null){
            dbCart.setNumber(dbCart.getNumber() + 1);

            // 执行修改操作
            shoppingCartMapper.update(dbCart);

            return;
        }

        //  4. 如果不存在，就新增insert数据
        // 4.1 构建cart对象，封装缺少的属性， 先查询在封装
        if (shoppingCartDTO.getDishId() != null){
            // 说明是新增菜品
            Dish dish = dishMapper.findById(shoppingCartDTO.getDishId());

            cart.setName(dish.getName());
            cart.setImage(dish.getImage());
            cart.setAmount(dish.getPrice());
        }else {
            // 说明是新增套餐
            Setmeal setmeal = setmealMapper.getById(shoppingCartDTO.getSetmealId());

            cart.setName(setmeal.getName());
            cart.setImage(setmeal.getImage());
            cart.setAmount(setmeal.getPrice());
        }
        // number 第一次新增，默认就是1
        cart.setNumber(1);
        cart.setCreateTime(LocalDateTime.now());

        // 执行新增操作：
        shoppingCartMapper.save(cart);

    }


    /**
     *  查询当前用户的购物车列表
     * @return
     */
    @Override
    public List<ShoppingCart> list() {

        // 1. 得到当前用户id （用户端，用户只能查看自己的数据）
        Long userId = BaseContext.getCurrentId();

        // 2. 根据用户id查询购物车列表
        List<ShoppingCart> cartList = shoppingCartMapper.listByUserId(userId);

        return cartList;
    }

    /**
     *  清空当前用户购物车：
     *
     *
     */
    @Override
    public void clean() {

        // 1. 得到当前用户id （用户端，用户只能删除自己的数据）
        Long userId = BaseContext.getCurrentId();

        // 2. 根据用户id删除购物车
        shoppingCartMapper.deleteByUserId(userId);
    }
}
