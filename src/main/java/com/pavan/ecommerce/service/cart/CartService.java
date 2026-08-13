package com.pavan.ecommerce.service.cart;

import com.pavan.ecommerce.dto.cart.CartCreateRequest;
import com.pavan.ecommerce.dto.cart.CartResponse;
import jakarta.transaction.Transactional;

import java.util.List;

public interface CartService {
    boolean addProductToCart(String userId,CartCreateRequest cartCreateRequest);
    List<CartResponse> getAllCartItemByUserId(String userId);

    @Transactional
    Boolean deleteItemFromCart(String userId, Long productId);

    void clearCart(String userId);
}
