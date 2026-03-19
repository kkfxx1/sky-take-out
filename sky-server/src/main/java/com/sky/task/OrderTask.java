package com.sky.task;


import com.sky.constant.MessageConstant;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 *  订单的定时任务处理
 */
@Component
@Slf4j
public class OrderTask {

    @Autowired
    private OrderMapper orderMapper;


    /**
     * 处理订单支付超时：
     *
     * 需求： 每分钟检测一次，是否存在超过15分钟，且订单状态为 1未支付 的订单，
     *       如果有，就将状态改为 6已取消， 并且设置取消时间 取消原因的数据，进行修改操作。
     * eg:
     *       11:07 当前
     *       10:52 之前的未支付订单 就要查出来
     */
    @Scheduled(cron = "0 * * * * ? " )
    public void doOrderTimeOut() {

        log.info("----------- 处理订单支付超时 执行了...");

        // 1. 封装查询条件： 15分钟前的时间 + 订单状态为 1未支付
        // 算出当前时间 - 15分钟
        LocalDateTime dateTime = LocalDateTime.now().minusMinutes(15);
        Orders orders = new Orders();
        orders.setOrderTime(dateTime);
        orders.setStatus(Orders.PENDING_PAYMENT);

        // 2. 查询 订单表
        List<Orders> ordersList = orderMapper.findOrderListByStatusAndLTOrderTime(orders);

        // 3. 遍历数据，将状态改为 6已取消， 并且设置取消时间 取消原因的数据
        for (Orders o : ordersList) {
            o.setStatus(Orders.CANCELLED);
            o.setCancelTime(LocalDateTime.now());
            o.setCancelReason(MessageConstant.ORDER_TIME_OUT);

            // 4. 执行修改操作
            orderMapper.update(o);
        }


    }




    /**
     * 处理派送中订单长时间未签收：
     *
     * 需求： 每天凌晨1点检测一次，是否存在前一天 4派送中的订单
     *       如果有，就将状态改为 5已完成， 进行修改操作。
     */
    @Scheduled(cron = "0 0 1 * * ? " )
    public void doOrderDelivery() {

        log.info("----------- 处理派送中订单长时间未签收 执行了...");

        // 1. 封装查询条件： 前一天  + 4派送中的订单
        // 算出当前时间 - 1小时
        LocalDateTime dateTime = LocalDateTime.now().minusHours(1);
        Orders orders = new Orders();
        orders.setOrderTime(dateTime);
        orders.setStatus(Orders.DELIVERY_IN_PROGRESS);

        // 2. 查询 订单表
        List<Orders> ordersList = orderMapper.findOrderListByStatusAndLTOrderTime(orders);

        // 3. 遍历数据，将状状态改为 5已完成， 进行修改操作。
        for (Orders o : ordersList) {
            o.setStatus(Orders.COMPLETED);

            // 4. 执行修改操作
            orderMapper.update(o);
        }
        
    }





}
