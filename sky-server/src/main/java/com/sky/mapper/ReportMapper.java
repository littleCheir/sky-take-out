package com.sky.mapper;

import com.sky.entity.DailyTurnover;
import com.sky.entity.DailyUser;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface ReportMapper {

    /**
     * 查询明天营业额
     * @param map
     * @return
     */
    List<DailyTurnover> sumByDateRange(Map<String, Object> map);

}
