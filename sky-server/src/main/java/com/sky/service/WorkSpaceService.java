package com.sky.service;

import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;

public interface WorkSpaceService {

    /**
     * 今日运营数据查询
     * @return
     */
    BusinessDataVO getBusinessData();

    /**
     * 订单管理数据
     * @return
     */
    OrderOverViewVO getOverviewOrders();

    /**
     * 菜品总览
     * @return
     */
    DishOverViewVO getOverviewDishes();

    /**
     * 套餐总览
     * @return
     */
    SetmealOverViewVO getOverviewSetmeals();
}
