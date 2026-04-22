package com.takeaway.api.client;

import com.takeaway.api.dto.CartItemDTO;
import com.takeaway.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 购物车服务 Feign 接口。
 * 由订单服务读取结算商品，并在下单成功后清空已结算数据。
 */
@FeignClient(name = "takeaway-service-cart")
public interface CartClient {

    @GetMapping("/internal/carts/checked")
    Result<List<CartItemDTO>> listCheckedItems(@RequestParam("userId") Long userId);

    @DeleteMapping("/internal/carts/checked")
    Result<Void> clearCheckedItems(@RequestParam("userId") Long userId);
}
