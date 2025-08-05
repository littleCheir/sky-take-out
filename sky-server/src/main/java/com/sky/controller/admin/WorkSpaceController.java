package com.sky.controller.admin;

import com.sky.result.Result;
import com.sky.service.WorkSpaceService;
import com.sky.vo.BusinessDataVO;
import com.sky.vo.DishOverViewVO;
import com.sky.vo.OrderOverViewVO;
import com.sky.vo.SetmealOverViewVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 工作台
 */
@RequestMapping("/admin/workspace")
@RestController
@Api(tags = "工作台相关接口")
@Slf4j
public class WorkSpaceController {

    @Autowired
    private WorkSpaceService workSpaceService;

    /**
     * 今日运营数据查询
     * @return
     */
    @GetMapping("/businessData")
    @ApiOperation("今日运营数据查询")
    public Result<BusinessDataVO> businessData(){
        log.info("今日运营数据查询");
        return Result.success(workSpaceService.getBusinessData());
    }

    /**
     * 订单管理
     * @return
     */
    @GetMapping("/overviewOrders")
    @ApiOperation("订单管理")
    public Result<OrderOverViewVO> overviewOrders(){
        log.info("订单管理");
        return Result.success(workSpaceService.getOverviewOrders());
    }

    /**
     * 菜品总览
     * @return
     */
    @GetMapping("/overviewDishes")
    @ApiOperation("菜品总览")
    public Result<DishOverViewVO> overviewDishes(){
        log.info("菜品总览");
        return Result.success(workSpaceService.getOverviewDishes());
    }

    /**
     * 套餐总览
     * @return
     */
    @GetMapping("/overviewSetmeals")
    @ApiOperation("套餐总览")
    public Result<SetmealOverViewVO> overviewSetmeals(){
        log.info("套餐总览");
        return Result.success(workSpaceService.getOverviewSetmeals());
    }

}
