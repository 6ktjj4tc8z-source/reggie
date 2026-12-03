package com.itheima.reggie.dto;

import com.itheima.reggie.entity.OrderDetail;
import com.itheima.reggie.entity.Orders;
import lombok.Data;

import java.util.List;

/**
 * 订单明细数据传输对象（订单 + 订单明细集合）
 * 对应教材 10.3.5 订单明细分页查询
 */
@Data
public class OrdersDto extends Orders {

    /**
     * 当前订单包含的订单明细集合
     */
    private List<OrderDetail> orderDetails;
}
