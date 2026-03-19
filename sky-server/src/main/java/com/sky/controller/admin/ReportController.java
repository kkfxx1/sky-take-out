package com.sky.controller.admin;


import com.sky.result.Result;
import com.sky.service.ReportService;
import com.sky.vo.OrderReportVO;
import com.sky.vo.SalesTop10ReportVO;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;

/**
 *  数据报表统计模块
 */
@RestController
@RequestMapping("/admin/report")
@Slf4j
@Api(tags = "数据报表统计模块")
public class ReportController {


    @Autowired
    private ReportService reportService;

    /**
     * 营业额统计
     */
    @ApiOperation("营业额统计")
    @GetMapping("/turnoverStatistics")
    public Result<TurnoverReportVO> turnoverStatistics(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {

        log.info("----营业额统计进入了，开始日期：{}，结束日期：{}", begin, end);

        // 调用service完成业务处理
        TurnoverReportVO turnoverReportVO = reportService.turnoverStatistics(begin, end);


        return Result.success(turnoverReportVO);
    }


    /**
     * 用户统计
     */
    @ApiOperation("用户统计")
    @GetMapping("/userStatistics")
    public Result<UserReportVO> userStatistics(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {


        // 调用service完成业务处理
        UserReportVO userReportVO = reportService.userStatistics(begin, end);


        return Result.success(userReportVO);
    }


    /**
     * 订单统计
     */
    @ApiOperation("订单统计")
    @GetMapping("/ordersStatistics")
    public Result<OrderReportVO> orderStatistics(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {


        // 调用service完成业务处理
        OrderReportVO orderReportVO = reportService.orderStatistics(begin, end);

        return Result.success(orderReportVO);
    }


    /**
     * 销量排行榜TOP10
     */
    @ApiOperation("销量排行榜TOP10")
    @GetMapping("/top10")
    public Result<SalesTop10ReportVO> top10(
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate begin,
            @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate end) {


        // 调用service完成业务处理
        SalesTop10ReportVO top10ReportVO = reportService.top10(begin, end);


        return Result.success(top10ReportVO);
    }





    /**
     * 运营数据报表导出：
     *
     *
     * 注意： 报表导出需要我们通过响应对象，进行输出流响应，在客户端形成下载，需要想service传递response对象
     */
    @ApiOperation("运营数据报表导出")
    @GetMapping("/export")
    public void export(HttpServletResponse response){

        // 调用service完成报表导出
        reportService.export(response);
    }











}



