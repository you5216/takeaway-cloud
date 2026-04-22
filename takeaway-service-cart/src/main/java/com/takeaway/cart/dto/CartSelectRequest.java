package com.takeaway.cart.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 修改购物车选中状态请求。
 */
@Data
public class CartSelectRequest {

    @NotNull(message = "选中状态不能为空")
    private Boolean selected;
}
