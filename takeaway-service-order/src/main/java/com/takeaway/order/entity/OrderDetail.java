package com.takeaway.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.takeaway.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 订单明细实体类。
 * 这里后续需要完成 order_detail 表字段映射。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_detail")
public class OrderDetail extends BaseEntity {

    private Long orderId;

    private Long productId;

    private String productName;

    private BigDecimal productPrice;

    private Integer quantity;

    private BigDecimal amount;
}
