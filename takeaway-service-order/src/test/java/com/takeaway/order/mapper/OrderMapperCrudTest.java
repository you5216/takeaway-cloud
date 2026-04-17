package com.takeaway.order.mapper;

import com.takeaway.order.entity.OrderDetail;
import com.takeaway.order.entity.OrderInfo;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class OrderMapperCrudTest {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Test
    void canInsertAndQueryOrderInfoAndDetail() {
        OrderInfo info = new OrderInfo();
        info.setOrderNo("T" + UUID.randomUUID().toString().replace("-", ""));
        info.setUserId(1L);
        info.setAddressId(1L);
        info.setTotalAmount(new BigDecimal("10.00"));
        info.setPayAmount(new BigDecimal("10.00"));
        info.setStatus(0);
        info.setRemark("mapper-crud-test");

        int inserted = orderMapper.insert(info);
        assertEquals(1, inserted);
        assertNotNull(info.getId());

        OrderDetail detail = new OrderDetail();
        detail.setOrderId(info.getId());
        detail.setProductId(1L);
        detail.setProductName("Test Product");
        detail.setProductPrice(new BigDecimal("10.00"));
        detail.setQuantity(1);
        detail.setAmount(new BigDecimal("10.00"));

        int insertedDetail = orderDetailMapper.insert(detail);
        assertEquals(1, insertedDetail);
        assertNotNull(detail.getId());

        OrderInfo dbInfo = orderMapper.selectById(info.getId());
        assertNotNull(dbInfo);
        assertEquals(info.getOrderNo(), dbInfo.getOrderNo());

        OrderDetail dbDetail = orderDetailMapper.selectById(detail.getId());
        assertNotNull(dbDetail);
        assertEquals(info.getId(), dbDetail.getOrderId());
    }
}

