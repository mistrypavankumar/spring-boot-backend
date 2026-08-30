package com.ecom.order.service.cart;

import com.ecom.order.clients.productService.ProductServiceClient;
import com.ecom.order.clients.userService.UserServiceClient;
import com.ecom.order.dto.cart.CartCreateRequest;
import com.ecom.order.dto.cart.CartResponse;
import com.ecom.order.dto.cart.ProductResponse;
import com.ecom.order.dto.cart.UserResponse;
import com.ecom.order.modal.Cart;
import com.ecom.order.repository.CartRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductServiceClient productServiceClient;
    private final UserServiceClient userServiceClient;

    int attempt  = 0;

//    @CircuitBreaker(name = "productService", fallbackMethod = "addToCartFallback")
    @Retry(name = "productService", fallbackMethod = "addToCartFallback")
    @Override
    public boolean addProductToCart(Long userId, CartCreateRequest cartCreateRequest) {

        System.out.println("Attempt " + attempt++);

        // validate productId
        ProductResponse product = productServiceClient.getProductById(cartCreateRequest.getProductId());

        if(product == null){
            return false;
        }

        if(product.getStockQuantity() < cartCreateRequest.getQuantity())
            return false;

        // validate userId
        UserResponse user = userServiceClient.getUserById(userId);

        if(user == null){
            return false;
        }

        // Now check weather product exists in cart and by the user then update cart
        Cart existingCart = cartRepository.findByUserIdAndProductId(userId, cartCreateRequest.getProductId());

        if(existingCart != null){
            // update cart
            existingCart.setQuantity(existingCart.getQuantity() + cartCreateRequest.getQuantity());
            existingCart.setPrice(BigDecimal.valueOf(100)); //TODO: need to change this hard coded value
            cartRepository.save(existingCart);
        }else{
            // add to cart
            Cart newCart = Cart.builder()
                    .userId(userId)
                    .productId(cartCreateRequest.getProductId())
                    .quantity(cartCreateRequest.getQuantity())
                    .price(BigDecimal.valueOf(100)) //Todo: need to change this hard coded value
                    .build();

            cartRepository.save(newCart);
        }

        return true;
    }

    public boolean addToCartFallback(Long userId, CartCreateRequest cartCreateRequest, Exception exception){

        exception.printStackTrace();
        System.out.println("FALLBACK CALLED");
        return false;
    }

    @Override
    public List<CartResponse> getAllCartItemByUserId(Long userId) {
        List<Cart> cartList = cartRepository.findByUserId(userId);
        return cartList.stream()
                .map(this::mapToCartResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public Boolean deleteItemFromCart(Long userId, Long productId) {
        Cart cart =  cartRepository.findByUserIdAndProductId(userId, productId);

        if(cart != null){
            cartRepository.delete(cart);
            return true;
        }

        return false;
    }

    @Override
    public void clearCart(Long userId) {
        cartRepository.deleteByUserId(userId);
    }

    private CartResponse mapToCartResponse(Cart cart) {
        return CartResponse.builder()
                .id(cart.getId())
                .productId(cart.getProductId())
                .totalQuantity(cart.getQuantity())
                .totalPrice(cart.getPrice())
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .build();
    }
}
