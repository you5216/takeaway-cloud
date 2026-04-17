package com.takeaway.order.controller;

import com.takeaway.common.constant.OrderStatusEnum;
import com.takeaway.common.result.Result;
import com.takeaway.order.entity.OrderInfo;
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
class OrderStatusApiTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private OrderMapper orderMapper;

    @Test
    void canUpdateOrderStatus() {
        OrderInfo info = new OrderInfo();
        try {
            info.setOrderNo("S" + UUID.randomUUID().toString().replace("-", ""));
            info.setUserId(1L);
            info.setAddressId(1L);
            info.setTotalAmount(new BigDecimal("10.00"));
            info.setPayAmount(new BigDecimal("10.00"));
            info.setStatus(OrderStatusEnum.PENDING_PAYMENT.getCode());
            info.setRemark("status-api-test");
            orderMapper.insert(info);

            String url = "http://localhost:" + port + "/orders/" + info.getId()
                    + "/status?status=" + OrderStatusEnum.PAID.getCode();
            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.PUT, null, String.class);

            assertEquals(200, resp.getStatusCodeValue(), resp.getBody());
            assertNotNull(resp.getBody());
            assertTrue(resp.getBody().contains("\"code\":" + Result.SUCCESS_CODE), resp.getBody());

            OrderInfo db = orderMapper.selectById(info.getId());
            assertNotNull(db);
            assertEquals(OrderStatusEnum.PAID.getCode(), db.getStatus());
        } finally {
            if (info.getId() != null) {
                orderMapper.deleteById(info.getId());
            }
        }
    }
}

