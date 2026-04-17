package com.takeaway.order.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class OrderCreateItemDTO {

    @NotNull(message = "productId不能为空")
    private Long productId;

    @NotNull(message = "productName不能为空")
    private String productName;

    @NotNull(message = "productPrice不能为空")
    private BigDecimal productPrice;

    @NotNull(message = "quantity不能为空")
    @Min(value = 1, message = "quantity必须>=1")
    private Integer quantity;
}

