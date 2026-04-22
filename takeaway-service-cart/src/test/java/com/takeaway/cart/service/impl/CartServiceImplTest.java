package com.takeaway.cart.service.impl;

import cn.hutool.json.JSONUtil;
import com.takeaway.api.dto.CartItemDTO;
import com.takeaway.cart.entity.CartItem;
import com.takeaway.common.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.StringRedisTemplate;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CartServiceImplTest {

    private static final String CART_KEY = "takeaway:cart:user:1";

    @Mock
    private StringRedisTemplate stringRedisTemplate;

    @Mock
    private HashOperations<String, Object, Object> hashOperations;

    private CartServiceImpl cartService;

    @BeforeEach
    void setUp() {
        cartService = new CartServiceImpl(stringRedisTemplate);
        when(stringRedisTemplate.opsForHash()).thenReturn(hashOperations);
    }

    @Test
    void shouldAddNewItemIntoRedisHash() {
        when(hashOperations.get(CART_KEY, "101")).thenReturn(null);

        CartItemDTO result = cartService.addItem(1L, 101L, "可乐", "cola.png",
                new BigDecimal("4.00"), 2, null);

        assertEquals(101L, result.getProductId());
        assertEquals(2, result.getQuantity());
        assertEquals(new BigDecimal("8.00"), result.getAmount());
        assertTrue(result.getSelected());

        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
        verify(hashOperations).put(eq(CART_KEY), eq("101"), valueCaptor.capture());
        CartItem savedItem = JSONUtil.toBean(valueCaptor.getValue(), CartItem.class);
        assertEquals("可乐", savedItem.getProductName());
        assertEquals(2, savedItem.getQuantity());
        assertTrue(savedItem.getSelected());
    }

    @Test
    void shouldMergeQuantityWhenItemAlreadyExists() {
        CartItem existingItem = CartItem.builder()
                .userId(1L)
                .productId(101L)
                .productName("可乐")
                .price(new BigDecimal("4.00"))
                .quantity(1)
                .selected(Boolean.FALSE)
                .build();
        when(hashOperations.get(CART_KEY, "101")).thenReturn(JSONUtil.toJsonStr(existingItem));

        CartItemDTO result = cartService.addItem(1L, 101L, "可乐", "cola.png",
                new BigDecimal("4.00"), 2, null);

        assertEquals(3, result.getQuantity());
        assertFalse(result.getSelected());

        ArgumentCaptor<String> valueCaptor = ArgumentCaptor.forClass(String.class);
        verify(hashOperations).put(eq(CART_KEY), eq("101"), valueCaptor.capture());
        CartItem savedItem = JSONUtil.toBean(valueCaptor.getValue(), CartItem.class);
        assertEquals(3, savedItem.getQuantity());
        assertFalse(savedItem.getSelected());
    }

    @Test
    void shouldReturnOnlyCheckedItems() {
        CartItem checkedItem = CartItem.builder()
                .productId(101L)
                .productName("牛肉饭")
                .price(new BigDecimal("22.00"))
                .quantity(1)
                .selected(Boolean.TRUE)
                .build();
        CartItem uncheckedItem = CartItem.builder()
                .productId(102L)
                .productName("可乐")
                .price(new BigDecimal("4.00"))
                .quantity(2)
                .selected(Boolean.FALSE)
                .build();
        when(hashOperations.values(CART_KEY)).thenReturn(Arrays.asList(
                JSONUtil.toJsonStr(uncheckedItem),
                JSONUtil.toJsonStr(checkedItem)
        ));

        List<CartItemDTO> result = cartService.listCheckedItems(1L);

        assertEquals(1, result.size());
        assertEquals(101L, result.get(0).getProductId());
        assertEquals(0, new BigDecimal("22.00").compareTo(result.get(0).getAmount()));
    }

    @Test
    void shouldDeleteOnlyCheckedItemsWhenClearingCheckedItems() {
        CartItem checkedItem = CartItem.builder()
                .productId(101L)
                .productName("牛肉饭")
                .price(new BigDecimal("22.00"))
                .quantity(1)
                .selected(Boolean.TRUE)
                .build();
        CartItem uncheckedItem = CartItem.builder()
                .productId(102L)
                .productName("可乐")
                .price(new BigDecimal("4.00"))
                .quantity(2)
                .selected(Boolean.FALSE)
                .build();
        when(hashOperations.values(CART_KEY)).thenReturn(Arrays.asList(
                JSONUtil.toJsonStr(checkedItem),
                JSONUtil.toJsonStr(uncheckedItem)
        ));

        cartService.clearCheckedItems(1L);

        verify(hashOperations).delete(eq(CART_KEY), eq("101"));
    }

    @Test
    void shouldSkipDeleteWhenNoCheckedItemExists() {
        CartItem uncheckedItem = CartItem.builder()
                .productId(102L)
                .productName("可乐")
                .price(new BigDecimal("4.00"))
                .quantity(2)
                .selected(Boolean.FALSE)
                .build();
        when(hashOperations.values(CART_KEY)).thenReturn(Collections.singletonList(JSONUtil.toJsonStr(uncheckedItem)));

        cartService.clearCheckedItems(1L);

        verify(hashOperations, never()).delete(eq(CART_KEY), any());
    }

    @Test
    void shouldThrowWhenRemovingMissingItem() {
        when(hashOperations.delete(CART_KEY, "101")).thenReturn(0L);

        BusinessException exception = assertThrows(BusinessException.class,
                () -> cartService.removeItem(1L, 101L));

        assertEquals("购物车商品不存在", exception.getMessage());
    }
}
