package com.takeaway.api.client;

import com.takeaway.api.dto.ProductInfoDTO;
import com.takeaway.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 商家菜品服务 Feign 接口。
 * 这里后续需要完成：
 * 1. 提供根据菜品 id 批量查询菜品信息接口。
 * 2. 提供价格校验、商品存在性校验等内部调用能力。
 */
@FeignClient(name = "takeaway-service-merchant")
public interface ProductClient {

    /**
     * 批量查询菜品信息（供订单服务创建订单时校验价格/商品可用性使用）。
     */
    @PostMapping("/internal/products/batch")
    Result<List<ProductInfoDTO>> batchGetProducts(@RequestBody List<Long> productIds);
}
