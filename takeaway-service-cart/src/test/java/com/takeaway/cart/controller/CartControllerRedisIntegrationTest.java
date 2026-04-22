package com.takeaway.cart.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.takeaway.cart.dto.CartAddRequest;
import com.takeaway.cart.dto.CartSelectRequest;
import com.takeaway.cart.dto.CartUpdateQuantityRequest;
import com.takeaway.common.constant.RedisKeyConstant;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 真实 Redis 接口联调测试。
 * 仅在显式开启 -Dredis.it.enabled=true 时执行。
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("it-redis")
@EnabledIfSystemProperty(named = "redis.it.enabled", matches = "true")
class CartControllerRedisIntegrationTest {

    private static final String USER_ID_HEADER = "X-User-Id";
    private static final long USER_ID = 91001L;
    private static final String CART_KEY = RedisKeyConstant.USER_CART_PREFIX + USER_ID;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @BeforeEach
    void setUp() {
        stringRedisTemplate.delete(CART_KEY);
    }

    @AfterEach
    void tearDown() {
        stringRedisTemplate.delete(CART_KEY);
    }

    @Test
    void shouldCompleteCartCrudFlowViaRealRedis() throws Exception {
        addItem(101L, "可乐", new BigDecimal("4.00"), 1, true)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(101))
                .andExpect(jsonPath("$.quantity").value(1));

        addItem(101L, "可乐", new BigDecimal("4.00"), 2, null)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(3));

        assertThat(stringRedisTemplate.opsForHash().size(CART_KEY)).isEqualTo(1L);

        CartUpdateQuantityRequest quantityRequest = new CartUpdateQuantityRequest();
        quantityRequest.setQuantity(5);
        mockMvc.perform(put("/carts/{productId}/quantity", 101)
                        .header(USER_ID_HEADER, USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(quantityRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(5));

        CartSelectRequest selectRequest = new CartSelectRequest();
        selectRequest.setSelected(false);
        mockMvc.perform(put("/carts/{productId}/selected", 101)
                        .header(USER_ID_HEADER, USER_ID)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(selectRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.selected").value(false));

        mockMvc.perform(get("/carts").header(USER_ID_HEADER, USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].productId").value(101))
                .andExpect(jsonPath("$[0].quantity").value(5))
                .andExpect(jsonPath("$[0].selected").value(false));

        mockMvc.perform(delete("/carts/{productId}", 101)
                        .header(USER_ID_HEADER, USER_ID))
                .andExpect(status().isOk());

        assertThat(stringRedisTemplate.opsForHash().size(CART_KEY)).isEqualTo(0L);

        mockMvc.perform(get("/carts").header(USER_ID_HEADER, USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldProvideAndClearCheckedItemsForOrderService() throws Exception {
        addItem(201L, "牛肉饭", new BigDecimal("22.00"), 1, true)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(201));

        addItem(202L, "柠檬茶", new BigDecimal("6.00"), 2, false)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.productId").value(202));

        assertThat(stringRedisTemplate.opsForHash().size(CART_KEY)).isEqualTo(2L);

        mockMvc.perform(get("/internal/carts/checked").param("userId", String.valueOf(USER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].productId").value(201))
                .andExpect(jsonPath("$[0].selected").value(true));

        mockMvc.perform(delete("/internal/carts/checked").param("userId", String.valueOf(USER_ID)))
                .andExpect(status().isOk());

        mockMvc.perform(get("/internal/carts/checked").param("userId", String.valueOf(USER_ID)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        mockMvc.perform(get("/carts").header(USER_ID_HEADER, USER_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].productId").value(202));
    }

    private org.springframework.test.web.servlet.ResultActions addItem(Long productId,
                                                                       String productName,
                                                                       BigDecimal price,
                                                                       int quantity,
                                                                       Boolean selected) throws Exception {
        CartAddRequest request = new CartAddRequest();
        request.setProductId(productId);
        request.setProductName(productName);
        request.setImageUrl("test.png");
        request.setPrice(price);
        request.setQuantity(quantity);
        request.setSelected(selected);
        return mockMvc.perform(post("/carts")
                .header(USER_ID_HEADER, USER_ID)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
    }
}