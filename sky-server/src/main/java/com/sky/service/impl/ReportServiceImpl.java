package com.sky.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.service.WorkspaceService;
import com.sky.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.poi.xssf.usermodel.XSSFCell;

@Service
@Slf4j
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private WorkspaceService workspaceService;

    @Override
    public TurnoverReportVO getTurnoverStatistics(LocalDate begin, LocalDate end) {
        // 1. 生成日期列表
        List<LocalDate> dateList = new ArrayList<>();
        LocalDate current = begin;
        while (!current.equals(end.plusDays(1))) {
            dateList.add(current);
            current = current.plusDays(1);
        }

        // 2. 查询每天营业额
        List<Double> turnoverList = new ArrayList<>();
        for (LocalDate date : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);  // 当天 00:00:00
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);    // 当天 23:59:59

            Map<String, Object> map = new HashMap<>();
            map.put("begin", beginTime);
            map.put("end", endTime);
            map.put("status", Orders.COMPLETED);

            Double turnover = orderMapper.sumByMap(map);
            turnover = turnover == null ? 0.0 : turnover;
            turnoverList.add(turnover);
        }

        // 3. 拼接返回结果
        return TurnoverReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .turnoverList(StringUtils.join(turnoverList, ","))
                .build();
    }

    public UserReportVO getUserStatistics(LocalDate begin, LocalDate end) {

        List<LocalDate> dateList = new ArrayList<>();
        dateList.add(begin);
        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        List<Integer> newUserList = new ArrayList<>();
        List<Integer> totalUserList = new ArrayList<>();

        for (LocalDate date : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);

            Map<String, Object> map = new HashMap<>();
            map.put("end", endTime);

            // 总用户数量（截止到当天结束）
            Integer totalUser = userMapper.countByMap(map);

            map.put("begin", beginTime);

            // 新增用户数量（当天注册）
            Integer newUser = userMapper.countByMap(map);

            totalUserList.add(totalUser);
            newUserList.add(newUser);
        }

        return UserReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .totalUserList(StringUtils.join(totalUserList, ","))
                .newUserList(StringUtils.join(newUserList, ","))
                .build();
    }

    public OrderReportVO getOrderStatistics(LocalDate begin, LocalDate end) {

        List<LocalDate> dateList = new ArrayList<>();

        dateList.add(begin);
        while (!begin.equals(end)) {
            begin = begin.plusDays(1);
            dateList.add(begin);
        }

        List<Integer> orderCountList = new ArrayList<>();
        List<Integer> validOrderCountList = new ArrayList<>();

        for (LocalDate date : dateList) {
            LocalDateTime beginTime = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endTime = LocalDateTime.of(date, LocalTime.MAX);
            Integer orderCount = getOrderCount(beginTime, endTime, null);
            Integer validOrderCount = getOrderCount(beginTime, endTime, Orders.COMPLETED);

            orderCountList.add(orderCount);
            validOrderCountList.add(validOrderCount);

        }
        Integer totalOrderCount = orderCountList.stream().reduce(Integer::sum).get();
        Integer validOrderCount = validOrderCountList.stream().reduce(Integer::sum).get();

        Double orderCompletionRate = 0.0;
        if (totalOrderCount != 0) {
            orderCompletionRate = validOrderCount.doubleValue() / totalOrderCount;
        }

        return OrderReportVO.builder()
                .dateList(StringUtils.join(dateList, ","))
                .orderCountList(StringUtils.join(orderCountList, ","))
                .validOrderCountList(StringUtils.join(validOrderCountList, ","))
                .totalOrderCount(totalOrderCount)
                .validOrderCount(validOrderCount)
                .orderCompletionRate(orderCompletionRate)
                .build();
    }

    private Integer getOrderCount(LocalDateTime begin, LocalDateTime end, Integer status) {
        Map<String, Object> map = new HashMap<>();
        map.put("begin", begin);
        map.put("end", end);
        if (status != null) {
            map.put("status", status);
        }
        return orderMapper.countByMap(map);
    }

    public SalesTop10ReportVO getSalesTop10(LocalDate begin, LocalDate end) {
        LocalDateTime beginTime =LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);

        List<GoodsSalesDTO> salesTop10 = orderMapper.getSalesTop10(beginTime, endTime);
        List<String> names=salesTop10.stream().map(GoodsSalesDTO::getName).collect(Collectors.toList());
        String nameList = StringUtils.join(names, ",");

        List<Integer>  numbers=salesTop10.stream().map(GoodsSalesDTO::getNumber).collect(Collectors.toList());
        String numberList = StringUtils.join(numbers, ",");
        return SalesTop10ReportVO
                .builder()
                .nameList(nameList)
                .numberList(numberList)
                .build();
    }


    public void exportBusinessData(HttpServletResponse response) {
        LocalDate dateBegin = LocalDate.now().minusDays(30);
        LocalDate dateEnd = LocalDate.now().minusDays(1);

        log.info("=== 开始导出报表 ===");
        log.info("日期范围: {} 至 {}", dateBegin, dateEnd);

        InputStream in = null;
        XSSFWorkbook excel = null;
        ServletOutputStream out = null;

        try {
            // 1. 读取模板
            in = this.getClass().getClassLoader().getResourceAsStream("template/运营数据报表模板.xlsx");
            if (in == null) {
                log.error("模板文件不存在");
                return;
            }
            log.info("模板文件读取成功");

            // 2. 创建Excel工作簿
            excel = new XSSFWorkbook(in);
            log.info("Excel工作簿创建成功，Sheet数量: {}", excel.getNumberOfSheets());

            // 3. 获取第一个Sheet（打印所有Sheet名称）
            for (int i = 0; i < excel.getNumberOfSheets(); i++) {
                log.info("Sheet[{}] 名称: {}", i, excel.getSheetName(i));
            }
            XSSFSheet sheet = excel.getSheetAt(0);
            log.info("使用Sheet: {}", sheet.getSheetName());

            // 4. 获取数据
            BusinessDataVO businessDataVO = workspaceService.getBusinessData(
                    LocalDateTime.of(dateBegin, LocalTime.MIN),
                    LocalDateTime.of(dateEnd, LocalTime.MAX));

            log.info("汇总数据:");
            log.info("  营业额: {}", businessDataVO.getTurnover());
            log.info("  订单完成率: {}", businessDataVO.getOrderCompletionRate());
            log.info("  新增用户: {}", businessDataVO.getNewUsers());
            log.info("  有效订单数: {}", businessDataVO.getValidOrderCount());
            log.info("  客单价: {}", businessDataVO.getUnitPrice());

            // 5. 写入数据 - 使用 getRow 并判断是否存在
            // 第2行（索引1）设置时间
            XSSFRow row1 = sheet.getRow(1);
            if (row1 == null) {
                row1 = sheet.createRow(1);
                log.info("创建第2行");
            }
            XSSFCell timeCell = row1.getCell(1);
            if (timeCell == null) {
                timeCell = row1.createCell(1);
            }
            timeCell.setCellValue("时间: " + dateBegin + "至" + dateEnd);
            log.info("时间写入完成");

            // 第4行（索引3）汇总数据
            XSSFRow row3 = sheet.getRow(3);
            if (row3 == null) {
                row3 = sheet.createRow(3);
                log.info("创建第4行");
            }
            // 确保单元格存在
            if (row3.getCell(2) == null) row3.createCell(2);
            if (row3.getCell(4) == null) row3.createCell(4);
            if (row3.getCell(6) == null) row3.createCell(6);

            row3.getCell(2).setCellValue(businessDataVO.getTurnover() != null ? businessDataVO.getTurnover() : 0);
            row3.getCell(4).setCellValue(businessDataVO.getOrderCompletionRate() != null ? businessDataVO.getOrderCompletionRate() : 0);
            row3.getCell(6).setCellValue(businessDataVO.getNewUsers() != null ? businessDataVO.getNewUsers() : 0);
            log.info("第4行数据写入完成");

            // 第5行（索引4）
            XSSFRow row4 = sheet.getRow(4);
            if (row4 == null) {
                row4 = sheet.createRow(4);
                log.info("创建第5行");
            }
            if (row4.getCell(2) == null) row4.createCell(2);
            if (row4.getCell(4) == null) row4.createCell(4);

            row4.getCell(2).setCellValue(businessDataVO.getValidOrderCount() != null ? businessDataVO.getValidOrderCount() : 0);
            row4.getCell(4).setCellValue(businessDataVO.getUnitPrice() != null ? businessDataVO.getUnitPrice() : 0);
            log.info("第5行数据写入完成");

            // 每日明细数据
            int dataCount = 0;
            for (int i = 0; i < 30; i++) {
                LocalDate date = dateBegin.plusDays(i);
                BusinessDataVO dateBusinessDataVO = workspaceService.getBusinessData(
                        LocalDateTime.of(date, LocalTime.MIN),
                        LocalDateTime.of(date, LocalTime.MAX));

                int rowIndex = i + 7;
                XSSFRow row = sheet.getRow(rowIndex);
                if (row == null) {
                    row = sheet.createRow(rowIndex);
                }

                // 确保所有单元格存在
                for (int cellIndex = 1; cellIndex <= 7; cellIndex++) {
                    if (row.getCell(cellIndex) == null) {
                        row.createCell(cellIndex);
                    }
                }

                row.getCell(1).setCellValue(date.toString());
                row.getCell(2).setCellValue(dateBusinessDataVO.getTurnover() != null ? dateBusinessDataVO.getTurnover() : 0);
                row.getCell(3).setCellValue(dateBusinessDataVO.getValidOrderCount() != null ? dateBusinessDataVO.getValidOrderCount() : 0);
                row.getCell(4).setCellValue(dateBusinessDataVO.getOrderCompletionRate() != null ? dateBusinessDataVO.getOrderCompletionRate() : 0);
                row.getCell(5).setCellValue(dateBusinessDataVO.getNewUsers() != null ? dateBusinessDataVO.getNewUsers() : 0);
                row.getCell(6).setCellValue(dateBusinessDataVO.getUnitPrice() != null ? dateBusinessDataVO.getUnitPrice() : 0);
                row.getCell(7).setCellValue(dateBusinessDataVO.getTurnover() != null ? dateBusinessDataVO.getTurnover() : 0);

                dataCount++;
            }
            log.info("每日明细数据写入完成，共 {} 条", dataCount);

            // 6. 输出到响应
            out = response.getOutputStream();
            excel.write(out);
            out.flush();

            log.info("=== 报表导出成功 ===");

        } catch (Exception e) {
            log.error("导出失败", e);
            e.printStackTrace();
        } finally {
            try {
                if (excel != null) excel.close();
                if (in != null) in.close();
            } catch (Exception e) {
                log.error("关闭资源失败", e);
            }
        }
    }
}