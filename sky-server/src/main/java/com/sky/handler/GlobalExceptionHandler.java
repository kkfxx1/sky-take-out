package com.sky.handler;

import com.sky.exception.BaseException;
import com.sky.result.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLIntegrityConstraintViolationException;

import static com.sky.constant.MessageConstant.*;

/**
 * 全局异常处理器，处理项目中抛出的业务异常
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 捕获业务异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result exceptionHandler(BaseException ex){
        log.error("异常信息：{}", ex.getMessage());
        return Result.error(ex.getMessage());
    }



    /**
     * 捕获SQL违反唯一性约束的异常
     * @param ex
     * @return
     */
    @ExceptionHandler
    public Result sqlIntegrityConstraintViolationExceptionHandler(SQLIntegrityConstraintViolationException ex){
        log.error("异常信息：{}", ex.getMessage());

        String message = ex.getMessage();
        // 我们可以进行友好提示： ’xxx‘已存在，请更换
        if (message.contains("Duplicate entry")){
            String[] words = message.split(" ");
            String msg = words[2] + ALREADY_EXISTS;

            return Result.error(msg);
        }

        return Result.error(UNKNOWN_ERROR);
    }



}
