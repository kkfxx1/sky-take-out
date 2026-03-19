package com.sky.service.impl;


import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private WorkspaceService workspaceService;

    /**
     * 营业额统计：
     * <p>
     * 注意：
     * 1. 营业额只查询 订单状态已完成
     * 2. 每一天的营业额分别查询当天 已完成订单的金额汇总
     * 3. 将每一天的日期 和 营业额 封装成 list字符串，中间逗号隔开
     * <p>
     * <p>
     * 10.1  -- 10.7
     *
     * @param begin
     * @param end
     * @return //日期，以逗号分隔，例如：2022-10-01,2022-10-02,2022-10-03
     * private String dateList;
     * <p>
     * //营业额，以逗号分隔，例如：406.0,1520.0,75.0
     * private String turnoverList;
     */
    @Override
    public TurnoverReportVO turnoverStatistics(LocalDate begin, LocalDate end) {

        // 1. 根据开始日期 和 结束日期，进行日期的累加
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);

        while (!begin.equals(end)) {
            begin = begin.plusDays(1);

            dateList.add(begin);
        }

        ArrayList turnoverList = new ArrayList<>();

        // 2. 遍历每一天的日期，查询当天（>=00:00:00 <=23:59:59）的 营业额（status = 5）
        for (LocalDate localDate : dateList) {
            // 需要得到开始的时间 和结束时间： 年月日时分秒： where order_time >= '2023-11-28 00:00:00' and order_time <= '2023-11-28 23:59:59'
            LocalDateTime beginTime = LocalDateTime.of(localDate, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(localDate, LocalTime.MAX);

            // 封装参数
            HashMap<Object, Object> map = new HashMap<>();
            map.put("beginTime", beginTime);
            map.put("endTime", endTime);
            map.put("status", Orders.COMPLETED);

            // 查询数据库：
            BigDecimal dayAmount = orderMapper.sumTurnoverByDateTime(map);

            if (dayAmount == null) {
                dayAmount = new BigDecimal(0.0);
            }

            // 将每天的金额存入list
            turnoverList.add(dayAmount);
        }


        // 3. 将日期的list、 营业额的list 转为字符串，中间逗号隔开
        String dateListStr = StringUtils.join(dateList, ",");
        String turnoverListStr = StringUtils.join(turnoverList, ",");


        return new TurnoverReportVO(dateListStr, turnoverListStr);
    }


    /**
     * 用户统计：
     * <p>
     * 分析需求实现步骤：
     * 1. 日期累加，并添加到 dateList
     * 2. 遍历每一天的日期，分别查询总用户数和新增用户数，分别封装进 totalUserList 和 newUserList
     * 3. 将三个list转为字符串并 逗号分隔，再返回vo
     * <p>
     * <p>
     * <p>
     * 10.01  10.30
     *
     * @param begin
     * @param end
     * @return
     */
    @Override
    public UserReportVO userStatistics(LocalDate begin, LocalDate end) {

        // 1. 日期累加，并添加到 dateList
        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);

        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        // 2. 遍历每一天的日期，分别查询总用户数和新增用户数，分别封装进 totalUserList 和 newUserList
        List<Integer> totalUserList = new ArrayList<>();
        List<Integer> newUserList = new ArrayList<>();

        for (LocalDate localDate : dateList) {

            // 2.1 得到日期时间参数
            // 2023-10-01 00:00:00
            LocalDateTime beginTime = LocalDateTime.of(localDate, LocalTime.MIN);
            // 2023-10-01 23:59:599999999
            LocalDateTime endTime = LocalDateTime.of(localDate, LocalTime.MAX);

            // 2.2 查询当日总用户数
            HashMap<Object, Object> map = new HashMap<>();
            map.put("endTime", endTime);

            // where create_time <= '2023-11-28 23:59:59';
            Integer dayTotalNum = userMapper.countByDate(map); // 1个条件


            // 2.3 查询当日新增用户数
            map.put("beginTime", beginTime);

            // where create_time >= '2023-11-28 00:00:00' and create_time <= '2023-11-28 23:59:59'
            Integer dayNewNum = userMapper.countByDate(map); // 2个条件

            totalUserList.add(dayTotalNum);
            newUserList.add(dayNewNum);
        }


        // 3. 将三个list转为字符串并 逗号分隔，再返回vo

        String dateListStr = StringUtils.join(dateList, ",");
        String totalUserListStr = StringUtils.join(totalUserList, ",");
        String newUserListStr = StringUtils.join(newUserList, ",");


        return new UserReportVO(dateListStr, totalUserListStr, newUserListStr);
    }


    /**
     * 订单统计：
     * <p>
     * 步骤分析：
     * 1. 日期累加，封装dateList
     * 2. 遍历每天日期，查询每天的订单总数,封装到orderCountList：  where ordertime >= 2023-10-01 00:00:00 ordertime and <=2023-10-01 23:59:59
     * 3. 查询每天的有效订单数，封装到 validOrderCountList： where  ordertime >=00:00:00 and  ordertime <=23:59:59 and status =5
     * 4. 累加 orderCountList的总数： 得到totalOrderCount
     * 5. 累加 validOrderCountList总数： 得到 validOrderCount
     * 6. 算出百分比 orderCompletionRate = validOrderCount/ 得到totalOrderCount
     * <p>
     * <p>
     * <p>
     * //日期，以逗号分隔，例如：2022-10-01,2022-10-02,2022-10-03
     * private String dateList;
     * <p>
     * //每日订单数，以逗号分隔，例如：260,210,215
     * private String orderCountList;
     * <p>
     * //每日有效订单数，以逗号分隔，例如：20,21,10
     * private String validOrderCountList;
     * <p>
     * //订单总数
     * private Integer totalOrderCount;
     * <p>
     * //有效订单数
     * private Integer validOrderCount;
     * <p>
     * //订单完成率
     * private Double orderCompletionRate;
     *
     * @param begin
     * @param end
     * @return
     */
    @Override
    public OrderReportVO orderStatistics(LocalDate begin, LocalDate end) {

        // 1. 日期累加，封装dateList
        ArrayList<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        // 遍历每天日期
        ArrayList<Integer> orderCountList = new ArrayList<>();
        ArrayList<Integer> validOrderCountList = new ArrayList<>();

        Integer totalOrderCount = 0;
        Integer validOrderCount = 0;

        for (LocalDate localDate : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(localDate, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(localDate, LocalTime.MAX);

            // 2. 查询每天的订单总数,封装到orderCountList：where ordertime >= 2023-10-01 00:00:00 ordertime and <=2023-10-01 23:59:59
            HashMap<Object, Object> map = new HashMap<>();
            map.put("beginTime", beginTime);
            map.put("endTime", endTime);
            Integer orderCount = orderMapper.countByDate(map);

            orderCountList.add(orderCount);

            // 3. 查询每天的有效订单数，封装到 validOrderCountList： where  ordertime >=00:00:00 and  ordertime <=23:59:59 and status =5
            map.put("status", Orders.COMPLETED);
            Integer validCount = orderMapper.countByDate(map);

            validOrderCountList.add(validCount);

            // 4. 累加 orderCountList的总数： 得到totalOrderCount
            totalOrderCount += orderCount;

            // 5. 累加 validOrderCountList总数： 得到 validOrderCount
            validOrderCount += validCount;
        }


        // 6. 算出百分比 orderCompletionRate = validOrderCount/ 得到totalOrderCount
        Double orderCompletionRate = 0.0;
        // 为了程序健壮性：
        if (totalOrderCount != 0) {

            orderCompletionRate = validOrderCount * 1.0 / totalOrderCount;
        }

        // 7. 封装VO
        OrderReportVO orderReportVO = new OrderReportVO();
        orderReportVO.setDateList(StringUtils.join(dateList,","));
        orderReportVO.setOrderCountList(StringUtils.join(orderCountList,","));
        orderReportVO.setValidOrderCountList(StringUtils.join(validOrderCountList,","));
        orderReportVO.setTotalOrderCount(totalOrderCount);
        orderReportVO.setValidOrderCount(validOrderCount);
        orderReportVO.setOrderCompletionRate(orderCompletionRate);


        return orderReportVO;
    }


    /**
     *
     * 销量排行榜 top10
     *
     * 分析步骤：
     *  1. 根据 开始时间和结束时间 完成查询， 查询出排行榜对应的 name 、 number
     *  2. 要取出所有的name封装到 nameList
     *  3. 取出所有的number 封装到 numberList
     *  4. 将 nameList、numberList转化为 字符串逗号分隔，封装VO返回即可
     *
     * @param begin  2023-10-01
     * @param end    2023-10-31
     * @return
     */

    @Override
    public SalesTop10ReportVO top10(LocalDate begin, LocalDate end) {

        // 1. 根据 开始时间和结束时间 完成查询， 查询出排行榜对应的 name 、 number
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);

        HashMap<Object, Object> paramMap = new HashMap<>();
        paramMap.put("beginTime",beginTime);
        paramMap.put("endTime",endTime);

        List<Map> resultMap = orderMapper.top10(paramMap);

        ArrayList<String> nameList = new ArrayList<>();
        ArrayList<Integer> numberList = new ArrayList<>();
        for (Map map : resultMap) {
            // 2. 要取出所有的name封装到 nameList
            String name = (String) map.get("name");

            nameList.add(name);

            // 3. 取出所有的number 封装到 numberList
            BigDecimal num = (BigDecimal) map.get("num");
            numberList.add(num.intValue());
        }



        // 4. 将 nameList、numberList转化为 字符串逗号分隔，封装VO返回即可
        String nameListStr = StringUtils.join(nameList, ",");
        String numberListStr = StringUtils.join(numberList, ",");

        return new SalesTop10ReportVO(nameListStr,numberListStr);
    }


    /**
     *  报表导出
     * @param response
     */
    @Override
    @SneakyThrows
    public void export(HttpServletResponse response) {

        // 1. 读取模板文件
        InputStream inputStream = this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");

        // 1.2 得到工作簿对象
        XSSFWorkbook workbook = new XSSFWorkbook(inputStream);
        // 1.3 得到要导出excel的标签页
        XSSFSheet sheet = workbook.getSheetAt(0);


        // 2. 得到查询的日期范围 （2023-11-01---2023-11-30）
        // 先得到 now的日期， 往前推30天
        LocalDate beginDate = LocalDate.now().minusDays(30);
        LocalDate endDate = LocalDate.now().minusDays(1);

        // 3. 写入内容1： 日期范围
        XSSFRow row1 = sheet.getRow(1);
        String str1 = "时间："+beginDate+"至"+endDate;
        row1.getCell(1).setCellValue(str1);


        // 4. 写入内容2： 概览数据
        // 4.1 先查询 30天范围的总数据
        LocalDateTime beginTime = LocalDateTime.of(beginDate, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(endDate, LocalTime.MAX);
        BusinessDataVO businessDataVO = workspaceService.getBusinessData(beginTime, endTime);

        // 4.2 再写入概览数据
        XSSFRow row3 = sheet.getRow(3);

        // 第三行 写入营业额
        row3.getCell(2).setCellValue(businessDataVO.getTurnover());
        // 第三行 写入完成率
        row3.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate());
        // 第三行 写入新增用户数
        row3.getCell(6).setCellValue(businessDataVO.getNewUsers());

        // 第四行 写入有效订单
        XSSFRow row4 = sheet.getRow(4);
        row4.getCell(2).setCellValue(businessDataVO.getValidOrderCount());
        // 第四行 写入客单价
        row4.getCell(4).setCellValue(businessDataVO.getUnitPrice());


        // 5. 写入内容3： 明细数据
        for (int i = 0; i < 30; i++) {
            // 5.1 先查询30天每一天的数据
            LocalDateTime dayBegin = LocalDateTime.of(beginDate, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(beginDate, LocalTime.MAX);

            BusinessDataVO dayDataVO = workspaceService.getBusinessData(dayBegin, dayEnd);

            // 5.2 再写入到每一行
            XSSFRow row = sheet.getRow(7 + i);

            row.getCell(1).setCellValue(beginDate.toString());
            row.getCell(2).setCellValue(dayDataVO.getTurnover());
            row.getCell(3).setCellValue(dayDataVO.getValidOrderCount());
            row.getCell(4).setCellValue(dayDataVO.getOrderCompletionRate());
            row.getCell(5).setCellValue(dayDataVO.getUnitPrice());
            row.getCell(6).setCellValue(dayDataVO.getNewUsers());

            beginDate = beginDate.plusDays(1);
        }



        // 6. 输出流响应
        ServletOutputStream outputStream = response.getOutputStream();
        workbook.write(outputStream);

        // 7. 关闭资源
        outputStream.flush();
        outputStream.close();
        workbook.close();
    }

























}
