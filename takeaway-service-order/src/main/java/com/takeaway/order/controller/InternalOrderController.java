package com.takeaway.order.controller;

import com.takeaway.api.dto.PaySuccessCallbackDTO;
import com.takeaway.common.result.Result;
import com.takeaway.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 内部接口：供其他微服务调用（如支付回调）。
 */
@RestController
@RequestMapping("/internal/orders")
@RequiredArgsConstructor
public class InternalOrderController {

    private final OrderService orderService;

    @PostMapping("/pay/success")
    public Result<Void> paySuccess(@RequestBody PaySuccessCallbackDTO callback) {
        orderService.markPaid(callback);
        return Result.success();
    }
}

