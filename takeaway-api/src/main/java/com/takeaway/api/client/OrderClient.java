package com.takeaway.api.client;

import com.takeaway.api.dto.PaySuccessCallbackDTO;
import com.takeaway.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * 订单服务 Feign 接口。
 * 这里后续需要完成：
 * 1. 提供订单状态修改接口给支付服务调用。
 * 2. 提供订单详情查询接口给通知或支付模块使用。
 */
@FeignClient(name = "takeaway-service-order")
public interface OrderClient {

    /**
     * 支付成功回调：支付服务通知订单服务把订单置为已支付（幂等）。
     */
    @PostMapping("/internal/orders/pay/success")
    Result<Void> paySuccess(@RequestBody PaySuccessCallbackDTO callback);
}
