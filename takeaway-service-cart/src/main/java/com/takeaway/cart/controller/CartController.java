package com.takeaway.cart.controller;

import com.takeaway.api.dto.CartItemDTO;
import com.takeaway.cart.dto.CartAddRequest;
import com.takeaway.cart.dto.CartSelectRequest;
import com.takeaway.cart.dto.CartUpdateQuantityRequest;
import com.takeaway.cart.service.CartService;
import com.takeaway.common.exception.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;

/**
 * 购物车控制器。
 */
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping
public class CartController {

    private static final String USER_ID_HEADER = "X-User-Id";

    private final CartService cartService;

    @PostMapping("/carts")
    public CartItemDTO addItem(@Valid @RequestBody CartAddRequest request, HttpServletRequest httpServletRequest) {
        Long userId = resolveUserId(httpServletRequest);
        return cartService.addItem(userId,
                request.getProductId(),
                request.getProductName(),
                request.getImageUrl(),
                request.getPrice(),
                request.getQuantity(),
                request.getSelected());
    }

    @PutMapping("/carts/{productId}/quantity")
    public CartItemDTO updateQuantity(@PathVariable Long productId,
                                      @Valid @RequestBody CartUpdateQuantityRequest request,
                                      HttpServletRequest httpServletRequest) {
        Long userId = resolveUserId(httpServletRequest);
        return cartService.updateQuantity(userId, productId, request.getQuantity());
    }

    @PutMapping("/carts/{productId}/selected")
    public CartItemDTO updateSelected(@PathVariable Long productId,
                                      @Valid @RequestBody CartSelectRequest request,
                                      HttpServletRequest httpServletRequest) {
        Long userId = resolveUserId(httpServletRequest);
        return cartService.updateSelected(userId, productId, request.getSelected());
    }

    @DeleteMapping("/carts/{productId}")
    public void removeItem(@PathVariable Long productId, HttpServletRequest httpServletRequest) {
        Long userId = resolveUserId(httpServletRequest);
        cartService.removeItem(userId, productId);
    }

    @GetMapping("/carts")
    public List<CartItemDTO> listItems(HttpServletRequest httpServletRequest) {
        Long userId = resolveUserId(httpServletRequest);
        return cartService.listItems(userId);
    }

    @GetMapping("/internal/carts/checked")
    public List<CartItemDTO> listCheckedItems(@RequestParam("userId") Long userId) {
        return cartService.listCheckedItems(userId);
    }

    @DeleteMapping("/internal/carts/checked")
    public void clearCheckedItems(@RequestParam("userId") Long userId) {
        cartService.clearCheckedItems(userId);
    }

    private Long resolveUserId(HttpServletRequest request) {
        String headerUserId = request.getHeader(USER_ID_HEADER);
        if (StringUtils.hasText(headerUserId)) {
            return parseUserId(headerUserId);
        }
        String parameterUserId = request.getParameter("userId");
        if (StringUtils.hasText(parameterUserId)) {
            return parseUserId(parameterUserId);
        }
        throw new BusinessException("请求缺少用户标识");
    }

    private Long parseUserId(String userIdText) {
        try {
            Long userId = Long.valueOf(userIdText);
            if (userId <= 0L) {
                throw new BusinessException("用户标识不合法");
            }
            return userId;
        } catch (NumberFormatException e) {
            throw new BusinessException("用户标识不合法");
        }
    }
}
