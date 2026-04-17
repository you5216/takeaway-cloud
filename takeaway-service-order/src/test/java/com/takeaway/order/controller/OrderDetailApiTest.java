package com.takeaway.order.controller;

import com.takeaway.common.result.Result;
import com.takeaway.order.entity.OrderDetail;
import com.takeaway.order.entity.OrderInfo;
import com.takeaway.order.mapper.OrderDetailMapper;
import com.takeaway.order.mapper.OrderMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderDetailApiTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @Test
    void canGetOrderDetailById() {
        OrderInfo info = new OrderInfo();
        OrderDetail detail = new OrderDetail();
        try {
            info.setOrderNo("T" + UUID.randomUUID().toString().replace("-", ""));
            info.setUserId(1L);
            info.setAddressId(1L);
            info.setTotalAmount(new BigDecimal("18.00"));
            info.setPayAmount(new BigDecimal("18.00"));
            info.setStatus(0);
            info.setRemark("detail-api-test");
            orderMapper.insert(info);

            detail.setOrderId(info.getId());
            detail.setProductId(1L);
            detail.setProductName("Spicy Chicken Rice");
            detail.setProductPrice(new BigDecimal("18.00"));
            detail.setQuantity(1);
            detail.setAmount(new BigDecimal("18.00"));
            orderDetailMapper.insert(detail);

            String url = "http://localhost:" + port + "/orders/" + info.getId();
            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET, null, String.class);

            assertEquals(200, resp.getStatusCodeValue(), resp.getBody());
            assertNotNull(resp.getBody());
            assertTrue(resp.getBody().contains("\"code\":" + Result.SUCCESS_CODE), resp.getBody());
        } finally {
            if (detail.getId() != null) {
                orderDetailMapper.deleteById(detail.getId());
            }
            if (info.getId() != null) {
                orderMapper.deleteById(info.getId());
            }
        }
    }
}

