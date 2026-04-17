package com.takeaway.order.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.takeaway.api.client.ProductClient;
import com.takeaway.api.client.UserClient;
import com.takeaway.api.dto.AddressInfoDTO;
import com.takeaway.api.dto.PaySuccessCallbackDTO;
import com.takeaway.api.dto.ProductInfoDTO;
import com.takeaway.common.constant.OrderStatusEnum;
import com.takeaway.common.result.Result;
import com.takeaway.order.dto.OrderCreateItemDTO;
import com.takeaway.order.dto.OrderCreateRequest;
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
class OrderPayCallbackApiTest {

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
    void paySuccessShouldMarkOrderPaid() throws Exception {
        final long[] orderId = {0L};
        try {
            AddressInfoDTO addr = new AddressInfoDTO();
            addr.setId(1L);
            addr.setUserId(1L);
            Mockito.when(userClient.getAddressById(1L)).thenReturn(Result.success(addr));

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

            OrderCreateRequest createReq = new OrderCreateRequest();
            createReq.setUserId(1L);
            createReq.setAddressId(1L);
            createReq.setRemark("pay-callback-test");
            createReq.setItems(Collections.singletonList(item));

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            ResponseEntity<String> createResp = restTemplate.postForEntity(
                    "http://localhost:" + port + "/orders",
                    new HttpEntity<>(createReq, headers),
                    String.class
            );
            assertEquals(200, createResp.getStatusCodeValue(), createResp.getBody());
            JsonNode createRoot = objectMapper.readTree(createResp.getBody());
            assertEquals(Result.SUCCESS_CODE.intValue(), createRoot.get("code").asInt(), createResp.getBody());
            orderId[0] = createRoot.get("data").get("orderId").asLong();

            OrderInfo info = orderMapper.selectById(orderId[0]);
            assertNotNull(info);
            assertEquals(OrderStatusEnum.PENDING_PAYMENT.getCode(), info.getStatus());

            PaySuccessCallbackDTO callback = new PaySuccessCallbackDTO();
            callback.setOrderNo(info.getOrderNo());
            callback.setPayNo("P" + System.currentTimeMillis());
            callback.setPayAmount(new BigDecimal("36.00"));

            ResponseEntity<String> payResp = restTemplate.postForEntity(
                    "http://localhost:" + port + "/internal/orders/pay/success",
                    new HttpEntity<>(callback, headers),
                    String.class
            );
            assertEquals(200, payResp.getStatusCodeValue(), payResp.getBody());
            JsonNode payRoot = objectMapper.readTree(payResp.getBody());
            assertEquals(Result.SUCCESS_CODE.intValue(), payRoot.get("code").asInt(), payResp.getBody());

            OrderInfo updated = orderMapper.selectById(orderId[0]);
            assertNotNull(updated);
            assertEquals(OrderStatusEnum.PAID.getCode(), updated.getStatus());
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

