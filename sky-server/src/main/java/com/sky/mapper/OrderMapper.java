package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.dto.GoodsSalesDTO;
import com.sky.dto.OrdersPageQueryDTO;
import com.sky.entity.DailyOrders;
import com.sky.entity.DailyTurnover;
import com.sky.entity.Orders;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Mapper
public interface OrderMapper {

    /**
     * 添加数据
     *
     * @param orders
     */
    @Insert("insert into sky_take_out.orders (number, status, user_id, address_book_id, order_time, checkout_time, pay_method, pay_status, amount, remark, phone, address, user_name, consignee, cancel_reason, rejection_reason, cancel_time, estimated_delivery_time, delivery_status, delivery_time, pack_amount, tableware_number, tableware_status) " +
            "values (#{number}, #{status}, #{userId}, #{addressBookId}, #{orderTime}, #{checkoutTime}, #{payMethod}, #{payStatus}, #{amount}, #{remark}, #{phone}, #{address}, #{userName}, #{consignee}, #{cancelReason}, #{rejectionReason}, #{cancelTime}, #{estimatedDeliveryTime}, #{deliveryStatus}, #{deliveryTime}, #{packAmount}, #{tablewareNumber}, #{tablewareStatus})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(Orders orders);

    /**
     * 分页查询
     *
     * @param ordersPageQueryDTO
     * @return
     */
    Page<Orders> pageQuery(OrdersPageQueryDTO ordersPageQueryDTO);

    /**
     * 根据id查询订单
     *
     * @param id
     * @return
     */
    @Select("select * from sky_take_out.orders where id = #{id}")
    Orders getById(Integer id);

    /**
     * 根据订单号查询订单
     *
     * @param orderNumber
     */
    @Select("select * from sky_take_out.orders where number = #{orderNumber}")
    Orders getByNumber(String orderNumber);

    /**
     * 更新订单
     *
     * @param newOrder
     */
    void update(Orders newOrder);

    /**
     * 根据派送状态查询数量
     *
     * @param status
     * @return
     */
    @Select("select count(id) from sky_take_out.orders where status = #{status}")
    Integer countByStatus(Integer status);

    /**
     * 修改超时订单状态
     *
     * @param time
     * @param resourceStatus
     * @param targetStatus
     * @param reason
     * @param cancelTime
     */
    @Update("update sky_take_out.orders set status = #{targetStatus}, cancel_reason = #{reason}, cancel_time = #{cancelTime} " +
            "where status = #{resourceStatus} and order_time < #{time}")
    void updateByStatusAndOrderTimeTLE(LocalDateTime time, Integer resourceStatus, Integer targetStatus, String reason, LocalDateTime cancelTime);

    /**
     * 修改一直在派送中订单状态
     * @param time
     * @param resourceStatus
     * @param targetStatus
     */
    @Update("update sky_take_out.orders set status = #{targetStatus} " +
            "where status = #{resourceStatus} and order_time < #{time}")
    void updateByStatusAndOrderTimeDLE(LocalDateTime time, Integer resourceStatus, Integer targetStatus);

    /**
     * 查询明天营业额
     * @param map
     * @return
     */
    List<DailyTurnover> sumByDateRange(Map<String, Object> map);

    /**
     * 根据订单状态与时间返回每一天的订单总数
     * @param map
     * @return
     */
    List<DailyOrders> sumByStatusAndDate(Map<String, Object> map);

    /**
     * 根据日期返回销量前十的菜品
     *
     * @param beginTime
     * @param endTime
     * @return
     */
    List<GoodsSalesDTO> getTop10(LocalDateTime beginTime, LocalDateTime endTime);

    /**
     * 根据map返回订单数
     * @param map
     * @return
     */
    Integer countByMap(Map<String, Object> map);

    /**
     * 根据map返回营业额
     *
     * @param map
     * @return
     */
    Double sumByMap(Map<String, Object> map);
}
