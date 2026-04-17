package com.takeaway.order.service;

import com.takeaway.order.vo.OrderInfoVO;
import com.takeaway.order.vo.OrderSummaryVO;
import com.takeaway.order.vo.PageResult;
import com.takeaway.order.dto.OrderCreateRequest;
import com.takeaway.order.dto.OrderCreateFromCartRequest;
import com.takeaway.order.vo.OrderCreateResponse;
import com.takeaway.api.dto.PaySuccessCallbackDTO;

/**
 * 订单业务接口。
 * 这里后续需要完成：
 * 1. 下单业务方法。
 * 2. 订单查询与状态流转方法。
 */
public interface OrderService {

    OrderInfoVO getOrderDetail(Long orderId);

    PageResult<OrderSummaryVO> pageOrders(Long userId, long page, long size);

    void updateOrderStatus(Long orderId, Integer newStatus);

    OrderCreateResponse createOrder(OrderCreateRequest request);

    OrderCreateResponse createOrderFromCart(OrderCreateFromCartRequest request);

    void markPaid(PaySuccessCallbackDTO callback);
}
