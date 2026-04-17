package com.takeaway.api.dto;

/**
 * 菜品信息传输对象。
 * 这里后续需要完成：
 * 1. 封装菜品 id、名称、价格、图片、分类等字段。
 * 2. 供购物车和订单服务远程调用时使用。
 */
public class ProductInfoDTO {
    private Long id;
    private String name;
    private java.math.BigDecimal price;
    private Integer status;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public java.math.BigDecimal getPrice() {
        return price;
    }

    public void setPrice(java.math.BigDecimal price) {
        this.price = price;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}
