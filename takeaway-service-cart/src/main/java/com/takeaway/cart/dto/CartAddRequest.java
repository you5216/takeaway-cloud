package com.takeaway.cart.dto;

import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 加入购物车请求。
 */
@Data
public class CartAddRequest {

    @NotNull(message = "商品id不能为空")
    private Long productId;

    @NotBlank(message = "商品名称不能为空")
    private String productName;

    private String imageUrl;

    @NotNull(message = "商品价格不能为空")
    @DecimalMin(value = "0.00", inclusive = false, message = "商品价格必须大于0")
    private BigDecimal price;

    @NotNull(message = "商品数量不能为空")
    @Min(value = 1, message = "商品数量必须大于0")
    private Integer quantity;

    private Boolean selected;
}
