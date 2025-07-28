package com.sky.task;

import com.sky.entity.Orders;
import com.sky.mapper.OrderMapper;
import com.sky.service.OrderService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 定时任务类，用于定时处理订单状态
 */
@Component
@Slf4j
public class OrderTask {

    @Autowired
    private OrderMapper orderMapper;

    /**
     * 处理超时订单
     */
    @Scheduled(cron = "0 * * * * ?") //每分钟处理一次
    public void processTimeoutOrder() {
        log.info("处理超时订单: {}", LocalDateTime.now());
        LocalDateTime time = LocalDateTime.now().plusMinutes(-15);
        orderMapper.updateByStatusAndOrderTimeTLE(
                time,
                Orders.PENDING_PAYMENT,
                Orders.CANCELLED,
                "订单超时，自动取消",
                LocalDateTime.now()
        );
    }

    /**
     * 处理一直在派送中的订单
     */
    @Scheduled(cron = "0 0 1 * * ?") //每天凌晨一点处理一次
    public void processDeliveryOrder(){
        log.info("处理一直在派送中的订单: {}", LocalDateTime.now());
        LocalDateTime time = LocalDateTime.now().plusMinutes(-60);
        orderMapper.updateByStatusAndOrderTimeDLE(
                time,
                Orders.DELIVERY_IN_PROGRESS,
                Orders.COMPLETED
        );
    }

}
