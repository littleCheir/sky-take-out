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
public class DailyUser {
    //订单日期（天为单位）
    private LocalDate orderDate;
    //新增用户
    private Integer addUser;
}
