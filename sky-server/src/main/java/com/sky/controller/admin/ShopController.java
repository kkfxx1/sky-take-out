package com.sky.controller.admin;


import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.models.auth.In;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import static com.sky.constant.RedisConstant.SHOP_STATUS;

/**
 *  后台管理端的店铺controller
 */
@RestController("adminShopController")
@RequestMapping("/admin/shop")
@Slf4j
@Api(tags = "后台管理端的店铺管理模块")
public class ShopController {

    @Autowired
    private RedisTemplate redisTemplate;


    /**
     *  设置营业状态
     * @param status
     * @return
     */
    @ApiOperation("设置营业状态")
    @PutMapping("/{status}")
    public Result setStatus(@PathVariable Integer status) {

        // 存入redis
        redisTemplate.opsForValue().set(SHOP_STATUS,status);

        log.info("-----设置店铺状态为：{}",status);

        return Result.success();
    }


    /**
     *  查询营业状态
     */
    @ApiOperation("查询营业状态")
    @GetMapping("/status")
    public Result getStatus() {

        // 查询redis
        Integer status = (Integer) redisTemplate.opsForValue().get(SHOP_STATUS);

        log.info("-----当前店铺状态为：{}",status);

        return Result.success(status);
    }







}
