package com.sky.aop;


import com.sky.anno.MyAutoFill;
import com.sky.context.BaseContext;
import com.sky.enumeration.OperationType;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

import static com.sky.constant.AutoFillConstant.*;

/**
 *  自动填充的切面类
 *
 */
@Aspect
@Component
@Slf4j
public class AutoFillAspect {


    /**
     *  对 MyAutoFill 注解进行增强：
     *
     *  1. 获得 方法签名对象 --> 获得方法上的注解对象 --> 获得数据库操作类型
     *  2. 取出参数
     *  3. 生成当前时间 和 当前操作员 变量
     *  4. 判断操作类型： insert/update
     *     4.1 分别对 insert 进行赋值4项 : 获得set属性方法，利用反射赋值
     *     4.2 分别对 update 进行赋值2项 ： 获得set属性方法，利用反射赋值
     */
    @Around("@annotation(com.sky.anno.MyAutoFill)")
    public Object autoFill(ProceedingJoinPoint pjp) throws Throwable {

        log.info("-----------  AOP增强进入了 .....");

        // 1. 获得 方法签名对象 --> 获得方法上的注解对象 --> 获得数据库操作类型
        MethodSignature signature = (MethodSignature) pjp.getSignature();
        MyAutoFill myAutoFill = signature.getMethod().getAnnotation(MyAutoFill.class);
        OperationType operationType = myAutoFill.value();

        // 2. 取出参数
        Object[] args = pjp.getArgs();

        // 为了程序健壮性，判空
        if (args == null || args.length == 0){
            Object proceed = pjp.proceed(args);
            return proceed;
        }

        // 3. 生成当前时间 和 当前操作员 变量
        LocalDateTime now = LocalDateTime.now();
        Long currentId = BaseContext.getCurrentId();

        // 4. 判断操作类型： insert/update
        Object arg = args[0];
        //   4.1 分别对 insert 进行赋值4项 : 获得set属性方法，利用反射赋值
        if (OperationType.INSERT == operationType ){
            // 代表新增， 赋值4项
            // 通过反射，获得方法对象
            Method createTime = arg.getClass().getDeclaredMethod(SET_CREATE_TIME, LocalDateTime.class);
            Method updateTime = arg.getClass().getDeclaredMethod(SET_UPDATE_TIME, LocalDateTime.class);
            Method createUser = arg.getClass().getDeclaredMethod(SET_CREATE_USER, Long.class);
            Method updateUser = arg.getClass().getDeclaredMethod(SET_UPDATE_USER, Long.class);

            // 通过反射，进行方法赋值
            createTime.invoke(arg,now);
            updateTime.invoke(arg,now);
            createUser.invoke(arg,currentId);
            updateUser.invoke(arg,currentId);

        }else {
            //   4.2 分别对 update 进行赋值2项 ： 获得set属性方法，利用反射赋值
            Method updateTime = arg.getClass().getDeclaredMethod(SET_UPDATE_TIME, LocalDateTime.class);
            Method updateUser = arg.getClass().getDeclaredMethod(SET_UPDATE_USER, Long.class);

            // 通过反射，进行方法赋值
            updateTime.invoke(arg,now);
            updateUser.invoke(arg,currentId);
        }

        // 放行：
        Object proceed = pjp.proceed(args);

        return proceed;
    }
}
