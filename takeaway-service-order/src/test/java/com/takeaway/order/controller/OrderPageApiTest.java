package com.takeaway.order.controller;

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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderPageApiTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private OrderMapper orderMapper;

    @Test
    void canPageOrdersByUserId() {
        List<Long> insertedIds = new ArrayList<>();
        try {
            for (int i = 0; i < 3; i++) {
                OrderInfo info = new OrderInfo();
                info.setOrderNo("P" + UUID.randomUUID().toString().replace("-", ""));
                info.setUserId(1L);
                info.setAddressId(1L);
                info.setTotalAmount(new BigDecimal("10.00"));
                info.setPayAmount(new BigDecimal("10.00"));
                info.setStatus(0);
                info.setRemark("page-api-test");
                orderMapper.insert(info);
                insertedIds.add(info.getId());
            }

            String url = "http://localhost:" + port + "/orders/page?userId=1&page=1&size=2";
            ResponseEntity<String> resp = restTemplate.exchange(url, HttpMethod.GET, null, String.class);

            assertEquals(200, resp.getStatusCodeValue(), resp.getBody());
            assertNotNull(resp.getBody());
            assertTrue(resp.getBody().contains("\"code\":" + Result.SUCCESS_CODE), resp.getBody());
            assertTrue(resp.getBody().contains("\"records\""), resp.getBody());
        } finally {
            for (Long id : insertedIds) {
                if (id != null) {
                    orderMapper.deleteById(id);
                }
            }
        }
    }
}

