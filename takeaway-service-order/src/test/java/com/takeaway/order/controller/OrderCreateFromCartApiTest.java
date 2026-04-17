package com.takeaway.order.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.takeaway.api.client.CartClient;
import com.takeaway.api.client.ProductClient;
import com.takeaway.api.client.UserClient;
import com.takeaway.api.dto.AddressInfoDTO;
import com.takeaway.api.dto.CartItemDTO;
import com.takeaway.api.dto.ProductInfoDTO;
import com.takeaway.common.result.Result;
import com.takeaway.order.dto.OrderCreateFromCartRequest;
import com.takeaway.order.entity.OrderDetail;
import com.takeaway.order.entity.OrderInfo;
import com.takeaway.order.mapper.OrderDetailMapper;
import com.takeaway.order.mapper.OrderMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderCreateFromCartApiTest {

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

    @MockBean
    private CartClient cartClient;

    @Test
    void canCreateOrderFromCartAndClearCart() throws Exception {
        final long[] orderId = {0L};
        try {
            AddressInfoDTO addr = new AddressInfoDTO();
            addr.setId(1L);
            addr.setUserId(1L);
            Mockito.when(userClient.getAddressById(1L)).thenReturn(Result.success(addr));

            CartItemDTO ci = new CartItemDTO();
            ci.setProductId(1L);
            ci.setQuantity(2);
            Mockito.when(cartClient.listCheckedItems(1L)).thenReturn(Result.success(Collections.singletonList(ci)));
            Mockito.when(cartClient.clearCheckedItems(1L)).thenReturn(Result.success());

            ProductInfoDTO p = new ProductInfoDTO();
            p.setId(1L);
            p.setName("Spicy Chicken Rice");
            p.setPrice(new BigDecimal("18.00"));
            Mockito.when(productClient.batchGetProducts(Collections.singletonList(1L)))
                    .thenReturn(Result.success(Collections.singletonList(p)));

            OrderCreateFromCartRequest req = new OrderCreateFromCartRequest();
            req.setUserId(1L);
            req.setAddressId(1L);
            req.setRemark("from-cart-api-test");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<OrderCreateFromCartRequest> entity = new HttpEntity<>(req, headers);

            String url = "http://localhost:" + port + "/orders/from-cart";
            ResponseEntity<String> resp = restTemplate.postForEntity(url, entity, String.class);

            assertEquals(200, resp.getStatusCodeValue(), resp.getBody());
            assertNotNull(resp.getBody());

            JsonNode root = objectMapper.readTree(resp.getBody());
            assertEquals(Result.SUCCESS_CODE.intValue(), root.get("code").asInt(), resp.getBody());
            orderId[0] = root.get("data").get("orderId").asLong();
            assertTrue(orderId[0] > 0);

            OrderInfo info = orderMapper.selectById(orderId[0]);
            assertNotNull(info);
            assertEquals(new BigDecimal("36.00"), info.getPayAmount());

            long detailCount = orderDetailMapper.selectList(null).stream()
                    .filter(d -> orderId[0] == d.getOrderId())
                    .count();
            assertEquals(1, detailCount);

            Mockito.verify(cartClient, Mockito.times(1)).clearCheckedItems(1L);
        } finally {
            if (orderId[0] > 0) {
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

