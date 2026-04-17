package com.takeaway.order.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class OrderCreateFromCartRequest {

    @NotNull(message = "userId不能为空")
    private Long userId;

    @NotNull(message = "addressId不能为空")
    private Long addressId;

    private String remark;
}

