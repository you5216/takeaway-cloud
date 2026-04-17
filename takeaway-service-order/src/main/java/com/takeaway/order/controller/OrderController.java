package com.takeaway.order.controller;

import com.takeaway.common.result.Result;
import com.takeaway.order.dto.OrderCreateFromCartRequest;
import com.takeaway.order.dto.OrderCreateRequest;
import com.takeaway.order.service.OrderService;
import com.takeaway.order.vo.OrderCreateResponse;
import com.takeaway.order.vo.OrderInfoVO;
import com.takeaway.order.vo.OrderSummaryVO;
import com.takeaway.order.vo.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

/**
 * 订单控制器。
 * 这里后续需要完成：
 * 1. 创建订单接口。
 * 2. 查询订单列表和详情接口。
 * 3. 修改订单状态接口。
 */
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Result<OrderCreateResponse> create(@Valid @RequestBody OrderCreateRequest request) {
        return Result.success(orderService.createOrder(request));
    }

    @PostMapping("/from-cart")
    public Result<OrderCreateResponse> createFromCart(@Valid @RequestBody OrderCreateFromCartRequest request) {
        return Result.success(orderService.createOrderFromCart(request));
    }

    @GetMapping("/{orderId}")
    public Result<OrderInfoVO> detail(@PathVariable Long orderId) {
        return Result.success(orderService.getOrderDetail(orderId));
    }

    @GetMapping("/page")
    public Result<PageResult<OrderSummaryVO>> page(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size
    ) {
        return Result.success(orderService.pageOrders(userId, page, size));
    }

    @PutMapping("/{orderId}/status")
    public Result<Void> updateStatus(@PathVariable Long orderId, @RequestParam Integer status) {
        orderService.updateOrderStatus(orderId, status);
        return Result.success();
    }
}
