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
public class DailyTurnover {
    //订单日期（天为单位）
    private LocalDate orderDate;
    //每天营业额
    private Double dailyAmount;
}
