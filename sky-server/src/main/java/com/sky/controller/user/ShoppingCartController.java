package com.sky.controller.user;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;
import com.sky.result.Result;
import com.sky.service.ShoppingCartService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 *  用户购物车模块
 */
@RestController
@RequestMapping("/user/shoppingCart")
@Slf4j
@Api(tags = "用户购物车模块")
public class ShoppingCartController {

    @Autowired
    private ShoppingCartService shoppingCartService;

    /**
     *  添加购物车
     * @param shoppingCartDTO
     * @return
     */
    @ApiOperation("添加购物车")
    @PostMapping("/add")
    public Result add(@RequestBody ShoppingCartDTO shoppingCartDTO) {

        // 调用service完成业务处理
        shoppingCartService.add(shoppingCartDTO);

        return Result.success();
    }


    /**
     *  查询用户购物车列表
     */
    @ApiOperation("查询用户购物车列表")
    @GetMapping("/list")
    public Result list() {

        // 调用service查询：
       List<ShoppingCart> cartList = shoppingCartService.list();

       return Result.success(cartList);
    }


    /**
     *  清空当前用户购物车
     */
    @ApiOperation("清空当前用户购物车")
    @DeleteMapping("/clean")
    public Result clean() {

        // 调用service处理业务：
        shoppingCartService.clean();

        return Result.success();
    }















}
