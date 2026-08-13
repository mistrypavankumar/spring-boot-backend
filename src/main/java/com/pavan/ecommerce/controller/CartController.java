package com.pavan.ecommerce.controller;

import com.pavan.ecommerce.dto.cart.CartCreateRequest;
import com.pavan.ecommerce.dto.cart.CartResponse;
import com.pavan.ecommerce.service.cart.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping
    public ResponseEntity<String> addToCart(@RequestHeader("X-User-ID") String userId, @RequestBody CartCreateRequest cartCreateRequest){
        if(!cartService.addProductToCart(userId, cartCreateRequest)){
            return ResponseEntity.badRequest().body("Product Out of Stock or User not found or Product not found");
        };
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping
    public ResponseEntity<List<CartResponse>> getAllCartItemByUserId(@RequestHeader("X-User-ID") String userId){
        return new ResponseEntity<>(cartService.getAllCartItemByUserId(userId), HttpStatus.OK);
    }

    @DeleteMapping("/items/{productId}")
    public ResponseEntity<Boolean> removeFromCart(@RequestHeader("X-User-ID") String userId, @PathVariable  Long productId){
        boolean deleted =  cartService.deleteItemFromCart(userId, productId);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}
