package com.pavan.ecommerce.service.cart;

import com.pavan.ecommerce.dto.cart.CartCreateRequest;
import com.pavan.ecommerce.dto.cart.CartResponse;
import com.pavan.ecommerce.model.Cart;
import com.pavan.ecommerce.model.Product;
import com.pavan.ecommerce.model.User;
import com.pavan.ecommerce.repository.CartRepository;
import com.pavan.ecommerce.repository.ProductRepository;
import com.pavan.ecommerce.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.swing.text.html.Option;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    public boolean addProductToCart(String userId, CartCreateRequest cartCreateRequest) {

        // Look for product and validate it
        Optional<Product> optionalProduct = productRepository.findById(cartCreateRequest.getProductId());

        if(optionalProduct.isEmpty()){
            return false;
        }

        Product product = optionalProduct.get();

        if(product.getStockQuantity() < cartCreateRequest.getQuantity()){
            return false;
        }

        // Look for user and validate it
        Optional<User> optionalUser = userRepository.findById(Long.valueOf(userId));

        if(optionalUser.isEmpty()){
            return false;
        }

        User user = optionalUser.get();

        // Now check weather product exists in cart and by the user then update cart
        Cart existingCart = cartRepository.findByUserAndProduct(user, product);

        if(existingCart != null){
            // update cart
            existingCart.setQuantity(existingCart.getQuantity() + cartCreateRequest.getQuantity());
            existingCart.setPrice(product.getPrice().multiply(BigDecimal.valueOf(cartCreateRequest.getQuantity())));
            cartRepository.save(existingCart);
        }else{
            // add to cart
            Cart newCart = Cart.builder()
                    .user(user)
                    .product(product)
                    .quantity(cartCreateRequest.getQuantity())
                    .price(product.getPrice().multiply(BigDecimal.valueOf(cartCreateRequest.getQuantity())))
                    .build();

            cartRepository.save(newCart);
        }

        return true;
    }

    @Override
    public List<CartResponse> getAllCartItemByUserId(String userId) {
        userRepository.findById(Long.valueOf(userId)).orElseThrow(() -> new RuntimeException("User not found"));

        List<Cart> cartList = cartRepository.findByUserId(userId);
        return cartList.stream()
                .map(this::mapToCartResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    @Override
    public Boolean deleteItemFromCart(String userId, Long productId) {
        Optional<Product> optionalProduct = productRepository.findById(productId);

        Optional<User> optionalUser = userRepository.findById(Long.valueOf(userId));

        if(optionalProduct.isPresent() && optionalUser.isPresent()){
            cartRepository.deleteByUserAndProduct(optionalUser.get(), optionalProduct.get());
            return true;
        }

        return false;
    }

    @Override
    public void clearCart(String userId) {
        userRepository.findById(Long.valueOf(userId)).ifPresent(cartRepository::deleteByUser);
    }

    private CartResponse mapToCartResponse(Cart cart) {
        return CartResponse.builder()
                .id(cart.getId())
                .productId(cart.getProduct().getId())
                .productName(cart.getProduct().getName())
                .productPrice(cart.getProduct().getPrice())
                .totalQuantity(cart.getQuantity())
                .totalPrice(cart.getPrice())
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .build();
    }
}
