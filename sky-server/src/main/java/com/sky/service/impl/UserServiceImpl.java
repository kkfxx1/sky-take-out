package com.sky.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sky.constant.JwtClaimsConstant;
import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.mapper.UserMapper;
import com.sky.properties.JwtProperties;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import com.sky.utils.JwtUtil;
import com.sky.vo.EmployeeLoginVO;
import com.sky.vo.UserLoginVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    private static String WX_LOGIN_URL = "https://api.weixin.qq.com/sns/jscode2session";

    @Autowired
    private WeChatProperties weChatProperties;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private JwtProperties jwtProperties;

    /**
     *  微信登录业务处理：
     *   1. 接收授权码，调用微信接口，得到openid
     *   2. 如果有openid.代表登录成功，判断是否是新用户（如果是，就需要注册）
     *   3. 登录成功，需生成token，返回前端
     *
     * @param userLoginDTO
     * @return
     */
    @Override
    public UserLoginVO login(UserLoginDTO userLoginDTO) throws JsonProcessingException {

        //  1. 接收授权码，调用微信接口，得到openid
        // 1.1 构建请求的4个参数，封装map
        HashMap<String, String> map = new HashMap<>();
        map.put("appid",weChatProperties.getAppid());
        map.put("secret",weChatProperties.getSecret());
        map.put("js_code",userLoginDTO.getCode());
        map.put("grant_type","authorization_code");

        // 1.2 发送请求
        String jsonRet = HttpClientUtil.doGet(WX_LOGIN_URL, map);

        // 1.3 将json转换为 对象
        HashMap hashMap = objectMapper.readValue(jsonRet, HashMap.class);


        //  2. 如果有openid.代表登录成功，判断是否是新用户（如果是，就需要注册）
        String openid = (String) hashMap.get("openid");

        // 2.1 判断是否登录成功
        if ( openid == null || openid.length() == 0){
            // 没有openid,登录失败， 抛出自定义异常，终止运行,给出友好的提示
            throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        }

        // 2.2 登录成功，就要判断是否是新用户（根据openid查询数据库user表）
        User user = userMapper.findByOpenId(openid);

        if (user == null){
            // 新用户， 需要将用户信息保存到用户表
            user = new User();
            user.setOpenid(openid);
            user.setCreateTime(LocalDateTime.now());

            // 保存用户
            userMapper.save(user);
        }

        // 此时，user 一定有值

        //  3. 登录成功，需生成token，返回前端
        Map<String, Object> claims = new HashMap<>();
        claims.put(JwtClaimsConstant.USER_ID, user.getId());
        String token = JwtUtil.createJWT(
                jwtProperties.getUserSecretKey(),
                jwtProperties.getUserTtl(),
                claims);

        UserLoginVO userLoginVO = new UserLoginVO(user.getId(), openid, token);

        return userLoginVO;
    }
}
