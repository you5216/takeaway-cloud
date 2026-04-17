package com.takeaway.api.client;

import com.takeaway.api.dto.CartItemDTO;
import com.takeaway.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * 购物车服务 Feign 接口。
 * 这里后续需要完成：
 * 1. 查询当前用户选中的购物车菜品。
 * 2. 下单成功后清空已结算购物车项。
 */
@FeignClient(name = "takeaway-service-cart")
public interface CartClient {

    /**
     * 查询当前用户选中的购物车项（结算用）。
     */
    @GetMapping("/internal/cart/checked")
    Result<List<CartItemDTO>> listCheckedItems(@RequestParam("userId") Long userId);

    /**
     * 下单成功后清空已选中的购物车项。
     */
    @PostMapping("/internal/cart/checked/clear")
    Result<Void> clearCheckedItems(@RequestParam("userId") Long userId);
}
