package com.sky.controller.user;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.sky.dto.UserLoginDTO;
import com.sky.result.Result;
import com.sky.service.UserService;
import com.sky.vo.UserLoginVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 *  用户模块
 */
@RestController
@RequestMapping("/user/user")
@Slf4j
@Api(tags = "用户模块")
public class UserController {

    @Autowired
    private UserService userService;


    /**
     *  用户微信登录:
     *
     *    1. 接收授权码，调用微信接口，得到openid
     *    2. 如果有openid.代表登录成功，判断是否是新用户（如果是，就需要注册）
     *    3. 登录成功，需生成token，返回前端
     *
     *    4.还需要为后面的小程序的请求，做登录校验
     *
     * @param userLoginDTO
     * @return
     */
    @ApiOperation("用户微信登录")
    @PostMapping("/login")
    public Result<UserLoginVO> login(@RequestBody UserLoginDTO userLoginDTO) throws JsonProcessingException {

        log.info("--------- 用户授权登录请求进入了，授权码为：{}",userLoginDTO.getCode());

        // 调用service完成业务处理
        UserLoginVO userLoginVO = userService.login(userLoginDTO);


        return Result.success(userLoginVO);
    }




}
