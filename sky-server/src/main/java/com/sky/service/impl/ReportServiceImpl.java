package com.sky.service.impl;

import com.sky.entity.DailyTurnover;
import com.sky.entity.DailyUser;
import com.sky.entity.Orders;
import com.sky.exception.BaseException;
import com.sky.mapper.ReportMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.TurnoverReportVO;
import com.sky.vo.UserReportVO;
import org.apache.poi.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private ReportMapper reportMapper;
    @Autowired
    private UserMapper userMapper;

    /**
     * 营业额统计
     * @param begin
     * @param end
     * @return
     */
    public TurnoverReportVO turnoverStatistics(LocalDate begin, LocalDate end) {
        //获取timeList集合
        List<LocalDate> timeList = getTimeList(begin, end);

        //查询数据库，返回List<DailyTurnover>集合，将每一天的日期与营业额封装返回
        LocalDateTime beginTime = LocalDateTime.of(timeList.get(0), LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(timeList.get(timeList.size() - 1), LocalTime.MAX);
        Map<String, Object> map = new HashMap<>();
        map.put("begin", beginTime);
        map.put("end", endTime);
        map.put("status", Orders.COMPLETED);
        List<DailyTurnover> dailyTurnoverList = reportMapper.sumByDateRange(map);

        //创建turnoverMap，将dailyTurnoverList中数据映射到里面
        Map<LocalDate, Double> turnoverMap = new HashMap<>();
        for (DailyTurnover dailyTurnover : dailyTurnoverList) {
            turnoverMap.put(dailyTurnover.getOrderDate(), dailyTurnover.getDailyAmount());
        }

        //按照日期列表顺序将营业额数据填充到turnoverList中
        List<Double> turnoverList = new ArrayList<>();
        for (LocalDate date : timeList) {
            Double turnover = turnoverMap.getOrDefault(date, 0.0);
            turnoverList.add(turnover);
        }

        //创建并返回VO
        return TurnoverReportVO.builder()
                .turnoverList(StringUtil.join(",", turnoverList))
                .dateList(StringUtil.join(",", timeList))
                .build();
    }

    /**
     * 用户统计
     * @param begin
     * @param end
     * @return
     */
    public UserReportVO userStatistics(LocalDate begin, LocalDate end) {
        //获取timeList集合
        List<LocalDate> timeList = getTimeList(begin, end);

        //查询数据库，返回List<DailyUser>集合，将日期与新增用户数封装返回
        Map<String, Object> map = new HashMap<>();
        map.put("begin", LocalDateTime.of(timeList.get(0), LocalTime.MIN));
        map.put("end", LocalDateTime.of(timeList.get(timeList.size() - 1), LocalTime.MAX));
        List<DailyUser> dailyUserList = userMapper.getAddUserByDate(map);

        //创建addUserMap，将dailyUserList中数据映射到里面
        Map<LocalDate, Integer> addUserMap = new HashMap<>();
        for (DailyUser addUser : dailyUserList) {
            addUserMap.put(addUser.getOrderDate(), addUser.getAddUser());
        }

        //按照日期列表顺序将新增用户数据填充到addUserList中
        List<Integer> addUserList = new ArrayList<>();
        for (LocalDate date : timeList) {
            Integer addUser = addUserMap.getOrDefault(date, 0);
            addUserList.add(addUser);
        }

        //获取第一天用户总数
        Integer totalUser = userMapper.getTotalUserByCreateTime(LocalDateTime.of(timeList.get(0), LocalTime.MAX));

        //创建totalUserList，将数据添加到里面
        List<Integer> totalUserList = new ArrayList<>();
        totalUserList.add(totalUser);
        for (LocalDate date : timeList) {
            Integer addUser = addUserMap.getOrDefault(date, 0);
            totalUser += addUser;
            totalUserList.add(totalUser);
        }

        //返回对象
        return UserReportVO.builder()
                .dateList(StringUtil.join(",", timeList))
                .newUserList(StringUtil.join(",", addUserList))
                .totalUserList(StringUtil.join(",", totalUserList))
                .build();
    }

    /**
     * 私有方法，返回日期集合
     * @param begin
     * @param end
     * @return
     */
    private static List<LocalDate> getTimeList(LocalDate begin, LocalDate end) {
        //begin, end 合法性判断
        if(begin == null || end == null || begin.isAfter(end)) {
            throw new BaseException("日期传入错误");
        }

        //创建timeList集合，将日期时间存入
        List<LocalDate> timeList = new ArrayList<>();
        timeList.add(begin);
        while(!begin.isAfter(end)) {
            begin = begin.plusDays(1);
            timeList.add(begin);
        }

        return timeList;
    }

}
