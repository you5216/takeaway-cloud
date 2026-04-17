package com.takeaway.api.dto;

import java.math.BigDecimal;

/**
 * 支付成功回调（支付服务 -> 订单服务）的最小 DTO。
 */
public class PaySuccessCallbackDTO {
    private String orderNo;
    private String payNo;
    private BigDecimal payAmount;

    public String getOrderNo() {
        return orderNo;
    }

    public void setOrderNo(String orderNo) {
        this.orderNo = orderNo;
    }

    public String getPayNo() {
        return payNo;
    }

    public void setPayNo(String payNo) {
        this.payNo = payNo;
    }

    public BigDecimal getPayAmount() {
        return payAmount;
    }

    public void setPayAmount(BigDecimal payAmount) {
        this.payAmount = payAmount;
    }
}

