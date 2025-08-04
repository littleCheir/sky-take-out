package com.sky.service.impl;

import com.sky.dto.GoodsSalesDTO;
import com.sky.entity.DailyOrders;
import com.sky.entity.DailyTurnover;
import com.sky.entity.DailyUser;
import com.sky.entity.Orders;
import com.sky.exception.BaseException;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.ReportService;
import com.sky.vo.*;
import org.apache.poi.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.function.Function;

@Service
public class ReportServiceImpl implements ReportService {

    @Autowired
    private OrderMapper orderMapper;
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

        //调用方法返回数据
        List<Double> turnoverList = getList(
                timeList,
                Orders.COMPLETED,
                orderMapper::sumByDateRange,
                DailyTurnover::getOrderDate,
                DailyTurnover::getDailyAmount,
                begin,
                end,
                0.0
        );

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

        //调用方法返回数据
        List<Integer> addUserList = getList(
                timeList,
                null,
                userMapper::getAddUserByDate,
                DailyUser::getOrderDate,
                DailyUser::getAddUser,
                begin,
                end,
                0
        );
        Map<LocalDate, Integer> addUserMap = getMap(
                null,
                userMapper::getAddUserByDate,
                DailyUser::getOrderDate,
                DailyUser::getAddUser,
                begin,
                end
        );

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
     * 订单统计
     * @param begin
     * @param end
     * @return
     */
    public OrderReportVO OrdersStatistics(LocalDate begin, LocalDate end) {
        //获取timeList集合
        List<LocalDate> timeList = getTimeList(begin, end);

        //调用方法返回数据，总订单
        List<Integer> totalOrderList = getList(
                timeList,
                null,
                orderMapper::sumByStatusAndDate,
                DailyOrders::getOrderDate,
                DailyOrders::getOrderNumber,
                begin,
                end,
                0
        );
        //调用方法返回数据，有效订单
        List<Integer> validOrderList = getList(
                timeList,
                Orders.COMPLETED,
                orderMapper::sumByStatusAndDate,
                DailyOrders::getOrderDate,
                DailyOrders::getOrderNumber,
                begin,
                end,
                0
        );

        //计算订单总数以及有效订单总数
        Integer totalOrder = 0;
        for (Integer i : totalOrderList) {
            totalOrder += i;
        }
        Integer validOrder = 0;
        for (Integer i : validOrderList) {
            validOrder += i;
        }

        //计算订单完成率
        Double orderCompletionRate = totalOrder == 0 ? 0.0 : validOrder.doubleValue() / totalOrder;

        return OrderReportVO.builder()
                .dateList(StringUtil.join(",", timeList))
                .orderCountList(StringUtil.join(",", totalOrderList))
                .validOrderCountList(StringUtil.join(",", validOrderList))
                .totalOrderCount(totalOrder)
                .validOrderCount(validOrder)
                .orderCompletionRate(orderCompletionRate)
                .build();

    }

    /**
     * 统计销量排名前十的菜品
     * @param begin
     * @param end
     * @return
     */
    public SalesTop10ReportVO getTop10(LocalDate begin, LocalDate end) {
        //查询数据库，返回销量排名前十的List集合
        LocalDateTime beginTime = LocalDateTime.of(begin, LocalTime.MIN);
        LocalDateTime endTime = LocalDateTime.of(end, LocalTime.MAX);
        List<GoodsSalesDTO> top10 = orderMapper.getTop10(beginTime, endTime);
        //封装菜品名称集合
        List<String> dishNameList = new ArrayList<>();
        for (GoodsSalesDTO goods : top10) {
            dishNameList.add(goods.getName());
        }
        //封装菜品销量集合
        List<Integer> dishSalesList = new ArrayList<>();
        for (GoodsSalesDTO goods : top10) {
            dishSalesList.add(goods.getNumber());
        }
        //封装并返回数据
        return SalesTop10ReportVO.builder()
                .nameList(StringUtil.join(",", dishNameList))
                .numberList(StringUtil.join(",", dishSalesList))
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

    /**
     * 私有方法
     * 查询数据库，返回List集合，将日期与对应数据封装返回，
     * 再创建Map，将List集合中数据映射到里面，返回map集合
     * @param status
     * @param getList
     * @param getLocalDate
     * @param getU
     * @param begin
     * @param end
     * @return
     * @param <T>
     * @param <U>
     */
    private static <T, U> Map<LocalDate, U> getMap(
            Integer status, //状态
            Function<Map<String, Object>, List<T>> getList, //查询数据库
            Function<T, LocalDate> getLocalDate, //查询T中时间
            Function<T, U> getU, //查询T中对象
            LocalDate begin, //开始时间
            LocalDate end) {

        //从数据库中将相应数据查出来，封装到list集合中
        Map<String, Object> map = new HashMap<>();
        map.put("begin", LocalDateTime.of(begin, LocalTime.MIN));
        map.put("end", LocalDateTime.of(end, LocalTime.MAX));
        if(status != null){
            map.put("status", status);
        }
        List<T> list = getList.apply(map);

        //将list集合中的数据映射到map中并返回
        Map<LocalDate, U> resultMap = new HashMap<>();
        for (T t : list) {
            resultMap.put(getLocalDate.apply(t), getU.apply(t));
        }
        return resultMap;
    }

    /**
     * 私有方法
     * 返回含有数据的list集合
     * @param timeList
     * @param status
     * @param getList
     * @param getLocalDate
     * @param getU
     * @param begin
     * @param end
     * @param defaultValue
     * @return
     * @param <T>
     * @param <U>
     */
    private static <T, U> List<U> getList(
            List<LocalDate> timeList, //时间集合
            Integer status, //状态
            Function<Map<String, Object>, List<T>> getList, //查询数据库
            Function<T, LocalDate> getLocalDate, //查询T中时间
            Function<T, U> getU,
            LocalDate begin, //开始时间
            LocalDate end,
            U defaultValue){//查询T中对象
        //获取 时间->U 映射map
        Map<LocalDate, U> map = getMap(status, getList, getLocalDate, getU, begin, end);

        //创建集合，循环加入数据并返回
        List<U> list = new ArrayList<>();
        for(LocalDate date : timeList) {
            U value = map.getOrDefault(date, defaultValue);
            list.add(value);
        }
        return list;
    }

}
