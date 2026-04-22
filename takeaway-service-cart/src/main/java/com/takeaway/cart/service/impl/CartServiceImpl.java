package com.takeaway.cart.service.impl;

import cn.hutool.json.JSONUtil;
import com.takeaway.api.dto.CartItemDTO;
import com.takeaway.cart.entity.CartItem;
import com.takeaway.cart.service.CartService;
import com.takeaway.common.constant.RedisKeyConstant;
import com.takeaway.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 基于 Redis Hash 的购物车业务实现。
 */
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final StringRedisTemplate stringRedisTemplate;

    @Override
    public CartItemDTO addItem(Long userId,
                               Long productId,
                               String productName,
                               String imageUrl,
                               BigDecimal price,
                               Integer quantity,
                               Boolean selected) {
        validateUserId(userId);
        validatePrice(price);
        validateQuantity(quantity);
        validateProductName(productName);
        String cartKey = buildCartKey(userId);
        String productField = buildProductField(productId);
        CartItem existingItem = getCartItem(cartKey, productField);

        CartItem cartItem = CartItem.builder()
                .userId(userId)
                .productId(productId)
                .productName(productName)
                .imageUrl(imageUrl)
                .price(price)
                .quantity(existingItem == null ? quantity : existingItem.getQuantity() + quantity)
                .selected(resolveSelected(existingItem, selected))
                .build();

        saveCartItem(cartKey, productField, cartItem);
        return toDTO(cartItem);
    }

    @Override
    public CartItemDTO updateQuantity(Long userId, Long productId, Integer quantity) {
        validateUserId(userId);
        validateQuantity(quantity);
        String cartKey = buildCartKey(userId);
        String productField = buildProductField(productId);
        CartItem cartItem = getRequiredCartItem(cartKey, productField);
        cartItem.setQuantity(quantity);
        saveCartItem(cartKey, productField, cartItem);
        return toDTO(cartItem);
    }

    @Override
    public CartItemDTO updateSelected(Long userId, Long productId, Boolean selected) {
        validateUserId(userId);
        String cartKey = buildCartKey(userId);
        String productField = buildProductField(productId);
        CartItem cartItem = getRequiredCartItem(cartKey, productField);
        cartItem.setSelected(Boolean.TRUE.equals(selected));
        saveCartItem(cartKey, productField, cartItem);
        return toDTO(cartItem);
    }

    @Override
    public void removeItem(Long userId, Long productId) {
        validateUserId(userId);
        String cartKey = buildCartKey(userId);
        String productField = buildProductField(productId);
        Long deletedCount = stringRedisTemplate.opsForHash().delete(cartKey, productField);
        if (deletedCount == null || deletedCount == 0L) {
            throw new BusinessException("购物车商品不存在");
        }
    }

    @Override
    public List<CartItemDTO> listItems(Long userId) {
        validateUserId(userId);
        return listCartItems(userId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<CartItemDTO> listCheckedItems(Long userId) {
        validateUserId(userId);
        return listCartItems(userId).stream()
                .filter(item -> Boolean.TRUE.equals(item.getSelected()))
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public void clearCheckedItems(Long userId) {
        validateUserId(userId);
        String cartKey = buildCartKey(userId);
        Set<String> checkedFields = listCartItems(userId).stream()
                .filter(item -> Boolean.TRUE.equals(item.getSelected()))
                .map(item -> buildProductField(item.getProductId()))
                .collect(Collectors.toSet());
        if (CollectionUtils.isEmpty(checkedFields)) {
            return;
        }
        stringRedisTemplate.opsForHash().delete(cartKey, checkedFields.toArray());
    }

    private List<CartItem> listCartItems(Long userId) {
        String cartKey = buildCartKey(userId);
        List<Object> values = stringRedisTemplate.opsForHash().values(cartKey);
        if (values == null) {
            return Collections.emptyList();
        }
        return values.stream()
                .filter(Objects::nonNull)
                .map(this::deserialize)
                .sorted(Comparator.comparing(CartItem::getProductId))
                .collect(Collectors.toList());
    }

    private void validateUserId(Long userId) {
        if (userId == null || userId <= 0L) {
            throw new BusinessException("用户标识不能为空");
        }
    }

    private String buildCartKey(Long userId) {
        return RedisKeyConstant.USER_CART_PREFIX + userId;
    }

    private String buildProductField(Long productId) {
        if (productId == null || productId <= 0L) {
            throw new BusinessException("商品id不能为空");
        }
        return String.valueOf(productId);
    }

    private void validateProductName(String productName) {
        if (productName == null || productName.trim().isEmpty()) {
            throw new BusinessException("商品名称不能为空");
        }
    }

    private void validatePrice(BigDecimal price) {
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("商品价格必须大于0");
        }
    }

    private void validateQuantity(Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("商品数量必须大于0");
        }
    }

    private Boolean resolveSelected(CartItem existingItem, Boolean selected) {
        if (selected != null) {
            return selected;
        }
        if (existingItem != null && existingItem.getSelected() != null) {
            return existingItem.getSelected();
        }
        return Boolean.TRUE;
    }

    private CartItem getCartItem(String cartKey, String productField) {
        Object value = stringRedisTemplate.opsForHash().get(cartKey, productField);
        if (value == null) {
            return null;
        }
        return deserialize(value);
    }

    private CartItem getRequiredCartItem(String cartKey, String productField) {
        CartItem cartItem = getCartItem(cartKey, productField);
        if (cartItem == null) {
            throw new BusinessException("购物车商品不存在");
        }
        return cartItem;
    }

    private void saveCartItem(String cartKey, String productField, CartItem cartItem) {
        stringRedisTemplate.opsForHash().put(cartKey, productField, JSONUtil.toJsonStr(cartItem));
    }

    private CartItem deserialize(Object value) {
        return JSONUtil.toBean(String.valueOf(value), CartItem.class);
    }

    private CartItemDTO toDTO(CartItem cartItem) {
        BigDecimal amount = cartItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
        return CartItemDTO.builder()
                .productId(cartItem.getProductId())
                .productName(cartItem.getProductName())
                .imageUrl(cartItem.getImageUrl())
                .price(cartItem.getPrice())
                .quantity(cartItem.getQuantity())
                .amount(amount)
                .selected(cartItem.getSelected())
                .build();
    }
}
