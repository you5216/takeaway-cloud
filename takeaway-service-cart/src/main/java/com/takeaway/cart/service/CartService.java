package com.takeaway.cart.service;

import com.takeaway.api.dto.CartItemDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车业务接口。
 */
public interface CartService {

    CartItemDTO addItem(Long userId,
                        Long productId,
                        String productName,
                        String imageUrl,
                        BigDecimal price,
                        Integer quantity,
                        Boolean selected);

    CartItemDTO updateQuantity(Long userId, Long productId, Integer quantity);

    CartItemDTO updateSelected(Long userId, Long productId, Boolean selected);

    void removeItem(Long userId, Long productId);

    List<CartItemDTO> listItems(Long userId);

    List<CartItemDTO> listCheckedItems(Long userId);

    void clearCheckedItems(Long userId);
}
