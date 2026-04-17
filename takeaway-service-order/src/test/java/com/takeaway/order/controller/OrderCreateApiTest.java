package com.takeaway.order.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.takeaway.api.client.ProductClient;
import com.takeaway.api.client.UserClient;
import com.takeaway.api.dto.AddressInfoDTO;
import com.takeaway.api.dto.ProductInfoDTO;
import com.takeaway.common.result.Result;
import com.takeaway.order.dto.OrderCreateRequest;
import com.takeaway.order.dto.OrderCreateItemDTO;
import com.takeaway.order.entity.OrderDetail;
import com.takeaway.order.entity.OrderInfo;
import com.takeaway.order.mapper.OrderDetailMapper;
import com.takeaway.order.mapper.OrderMapper;
import org.mockito.Mockito;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderCreateApiTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderDetailMapper orderDetailMapper;

    @MockBean
    private UserClient userClient;

    @MockBean
    private ProductClient productClient;

    @Test
    void canCreateOrder() throws Exception {
        final long[] orderId = {0L};
        try {
            AddressInfoDTO dto = new AddressInfoDTO();
            dto.setId(1L);
            dto.setUserId(1L);
            Mockito.when(userClient.getAddressById(1L)).thenReturn(Result.success(dto));

            ProductInfoDTO p = new ProductInfoDTO();
            p.setId(1L);
            p.setName("Spicy Chicken Rice");
            p.setPrice(new BigDecimal("18.00"));
            Mockito.when(productClient.batchGetProducts(Collections.singletonList(1L)))
                    .thenReturn(Result.success(Collections.singletonList(p)));

            OrderCreateItemDTO item = new OrderCreateItemDTO();
            item.setProductId(1L);
            item.setProductName("Spicy Chicken Rice");
            item.setProductPrice(new BigDecimal("18.00"));
            item.setQuantity(2);

            OrderCreateRequest req = new OrderCreateRequest();
            req.setUserId(1L);
            req.setAddressId(1L);
            req.setRemark("create-api-test");
            req.setItems(Collections.singletonList(item));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<OrderCreateRequest> entity = new HttpEntity<>(req, headers);

            String url = "http://localhost:" + port + "/orders";
            ResponseEntity<String> resp = restTemplate.postForEntity(url, entity, String.class);

            assertEquals(200, resp.getStatusCodeValue(), resp.getBody());
            assertNotNull(resp.getBody());

            JsonNode root = objectMapper.readTree(resp.getBody());
            assertEquals(Result.SUCCESS_CODE.intValue(), root.get("code").asInt(), resp.getBody());
            assertNotNull(root.get("data"));
            orderId[0] = root.get("data").get("orderId").asLong();
            assertTrue(orderId[0] > 0);

            OrderInfo info = orderMapper.selectById(orderId[0]);
            assertNotNull(info);
            assertEquals(new BigDecimal("36.00"), info.getPayAmount());

            long detailCount = orderDetailMapper.selectList(null).stream()
                    .filter(d -> orderId[0] == d.getOrderId())
                    .count();
            assertEquals(1, detailCount);
        } finally {
            if (orderId[0] > 0) {
                // 先删明细，再删主表
                for (OrderDetail d : orderDetailMapper.selectList(null)) {
                    if (orderId[0] == d.getOrderId()) {
                        orderDetailMapper.deleteById(d.getId());
                    }
                }
                orderMapper.deleteById(orderId[0]);
            }
        }
    }
}

