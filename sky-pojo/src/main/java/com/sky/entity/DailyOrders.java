package com.sky.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DailyOrders {
    //日期时间
    private LocalDate orderDate;
    //数据库返回数据
    // 1.订单总数 2.有效订单数
    private Integer orderNumber;
}
