package com.takeaway.order.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class OrderCreateRequest {

    @NotNull(message = "userId不能为空")
    private Long userId;

    @NotNull(message = "addressId不能为空")
    private Long addressId;

    private String remark;

    @Valid
    @NotEmpty(message = "items不能为空")
    private List<OrderCreateItemDTO> items;
}

