package com.takeaway.api.client;

import com.takeaway.api.dto.AddressInfoDTO;
import com.takeaway.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 用户服务 Feign 接口。
 * 这里后续需要完成：
 * 1. 提供根据用户 id 查询用户信息接口。
 * 2. 提供根据地址 id 查询地址详情接口。
 * 3. 供订单服务等其他服务远程调用。
 */
@FeignClient(name = "takeaway-service-user")
public interface UserClient {

    /**
     * 根据地址 id 查询地址详情（供订单服务下单校验使用）。
     * 具体的 URL 需要 user 服务按该契约实现；联调时若调整，需同步更新调用方。
     */
    @GetMapping("/internal/addresses/{addressId}")
    Result<AddressInfoDTO> getAddressById(@PathVariable("addressId") Long addressId);
}
