package com.sky.controller.user;


import com.sky.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

import static com.sky.constant.RedisConstant.SHOP_STATUS;

/**
 *  用户端的店铺controller
 */
@RestController("userShopController")
@RequestMapping("/user/shop")
@Slf4j
@Api(tags = "用户端店铺模块")
public class ShopController {

    @Autowired
    private RedisTemplate redisTemplate;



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
