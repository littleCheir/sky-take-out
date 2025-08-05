package com.sky.service.impl;

import com.sky.entity.DailyUser;
import com.sky.entity.Dish;
import com.sky.entity.Orders;
import com.sky.mapper.DishMapper;
import com.sky.mapper.OrderMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.mapper.UserMapper;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WorkSpaceServiceImpl implements WorkSpaceService {

    @Autowired
    private OrderMapper orderMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DishMapper dishMapper;
    @Autowired
    private SetmealMapper setmealMapper;

    /**
     * 今日运营数据查询
     * @return
     */
    public BusinessDataVO getBusinessData() {
        /*
          营业额：当日已完成订单的总金额
          有效订单：当日已完成订单的数量
          订单完成率：有效订单数 / 总订单数
          平均客单价：营业额 / 有效订单数
          新增用户：当日新增用户的数量
         */
        // 当天开始时间 (00:00:00)
        LocalDateTime begin = LocalDate.now().atStartOfDay();
        // 当天结束时间 (23:59:59.999999999)
        LocalDateTime end = LocalDateTime.now().with(LocalTime.MAX);
        Map<String, Object> map = new HashMap<>();
        map.put("begin", begin);
        map.put("end", end);

        //查询总订单
        Integer totalOrders = orderMapper.countByMap(map);
        //查询有效订单
        map.put("status", Orders.COMPLETED);
        Integer validOrders = orderMapper.countByMap(map);
        //获取营业额
        Double turnover = orderMapper.sumByMap(map);
        //订单完成率
        Double orderCompletionRate = totalOrders == 0 ? 0.0 : validOrders.doubleValue() / totalOrders;
        //平均客单价
        Double unitPrice = validOrders == 0 ? 0.0 : turnover / validOrders;
        //新增用户总数
        List<DailyUser> addUserList = userMapper.getAddUserByDate(map);
        Integer addUser = 0;
        for (DailyUser user : addUserList) {
            addUser += user.getAddUser();
        }

        return BusinessDataVO.builder()
                .orderCompletionRate(orderCompletionRate)
                .newUsers(addUser)
                .turnover(turnover == null ? 0 : turnover)
                .unitPrice(unitPrice)
                .validOrderCount(validOrders)
                .build();
    }

    /**
     * 订单管理数据
     * @return
     */
    public OrderOverViewVO getOverviewOrders() {
        // 当天开始时间 (00:00:00)
        LocalDateTime begin = LocalDate.now().atStartOfDay();
        // 当天结束时间 (23:59:59.999999999)
        LocalDateTime end = LocalDateTime.now().with(LocalTime.MAX);
        Map<String, Object> map = new HashMap<>();
        map.put("begin", begin);
        map.put("end", end);

        //待接单数量
        map.put("status", Orders.TO_BE_CONFIRMED);
        Integer toBeConfirmedOrders = orderMapper.countByMap(map);

        //待派送数量
        map.put("status", Orders.DELIVERY_IN_PROGRESS);
        Integer deliveryInProgressOrders = orderMapper.countByMap(map);

        //已完成数量
        map.put("status", Orders.COMPLETED);
        Integer completedOrders = orderMapper.countByMap(map);

        //已取消数量
        map.put("status", Orders.CANCELLED);
        Integer cancelledOrders = orderMapper.countByMap(map);

        //全部订单
        map.put("status", null);
        Integer totalOrders = orderMapper.countByMap(map);

        return OrderOverViewVO.builder()
                .cancelledOrders(cancelledOrders)
                .allOrders(totalOrders)
                .completedOrders(completedOrders)
                .deliveredOrders(deliveryInProgressOrders)
                .waitingOrders(toBeConfirmedOrders)
                .build();
    }

    /**
     * 菜品总览
     * @return
     */
    public DishOverViewVO getOverviewDishes() {
        //0 停售 1 起售
        // 已启售数量
        Integer onSaleDishes = dishMapper.countByStatus(1);

        // 已停售数量
        Integer outOfSaleDishes = dishMapper.countByStatus(0);

        return DishOverViewVO.builder()
                .sold(onSaleDishes)
                .discontinued(outOfSaleDishes)
                .build();
    }

    /**
     * 套餐总览
     * @return
     */
    public SetmealOverViewVO getOverviewSetmeals() {
        // 已启售数量
        Integer onSaleSetmeal = setmealMapper.countByStatus(1);

        // 已停售数量
        Integer outOfSaleSetmeal = setmealMapper.countByStatus(0);

        return SetmealOverViewVO.builder()
                .sold(onSaleSetmeal)
                .discontinued(outOfSaleSetmeal)
                .build();
    }

}
