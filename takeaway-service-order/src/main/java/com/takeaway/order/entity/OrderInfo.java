package com.takeaway.order.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.takeaway.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

/**
 * 订单主表实体类。
 * 这里后续需要完成 order_info 表字段映射。
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_info")
public class OrderInfo extends BaseEntity {

    private String orderNo;

    private Long userId;

    private Long addressId;

    private BigDecimal totalAmount;

    private BigDecimal payAmount;

    private Integer status;

    private String remark;
}
