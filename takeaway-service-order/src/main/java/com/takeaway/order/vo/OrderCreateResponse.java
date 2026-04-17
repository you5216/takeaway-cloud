package com.takeaway.order.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderCreateResponse {
    private Long orderId;
    private String orderNo;
    private BigDecimal payAmount;
}

