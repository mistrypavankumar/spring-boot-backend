package com.ecom.order.service.cart;

import com.ecom.order.dto.cart.CartCreateRequest;
import com.ecom.order.dto.cart.CartResponse;
import jakarta.transaction.Transactional;

import java.util.List;

public interface CartService {
    boolean addProductToCart(Long userId,CartCreateRequest cartCreateRequest);
    List<CartResponse> getAllCartItemByUserId(Long userId);

    @Transactional
    Boolean deleteItemFromCart(Long userId, Long productId);

    void clearCart(Long userId);
}
