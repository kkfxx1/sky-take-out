package com.sky.task;


import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 *  定时任务调度入门演示
 */
//@Component
@Slf4j
public class MyTask01 {


    /**
     *  需求： 每个5秒执行一次这个方法
     */
//    @Scheduled(cron = "0/5 * * * * ?" )
    public void task01() {

        log.info("---------- 定时任务调度处理了.... ");
    }
}
