package com.takeaway.order.controller;

import com.takeaway.api.client.UserClient;
import com.takeaway.api.client.ProductClient;
import com.takeaway.api.dto.AddressInfoDTO;
import com.takeaway.api.dto.ProductInfoDTO;
import com.takeaway.common.result.Result;
import com.takeaway.order.dto.OrderCreateItemDTO;
import com.takeaway.order.dto.OrderCreateRequest;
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
class OrderCreateAddressValidationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private UserClient userClient;

    @MockBean
    private ProductClient productClient;

    @Test
    void shouldRejectWhenAddressNotBelongToUser() throws Exception {
        AddressInfoDTO dto = new AddressInfoDTO();
        dto.setId(1L);
        dto.setUserId(999L); // 故意不等于请求 userId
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
        item.setQuantity(1);

        OrderCreateRequest req = new OrderCreateRequest();
        req.setUserId(1L);
        req.setAddressId(1L);
        req.setRemark("validation-test");
        req.setItems(Collections.singletonList(item));

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<OrderCreateRequest> entity = new HttpEntity<>(req, headers);

        String url = "http://localhost:" + port + "/orders";
        ResponseEntity<String> resp = restTemplate.postForEntity(url, entity, String.class);

        assertEquals(200, resp.getStatusCodeValue(), resp.getBody());
        assertNotNull(resp.getBody());

        // GlobalExceptionHandler 会把 BusinessException 转成 code=500 的 Result
        assertTrue(resp.getBody().contains("\"code\":500"), resp.getBody());
        assertTrue(resp.getBody().contains("收货地址不属于当前用户"), resp.getBody());
    }
}

