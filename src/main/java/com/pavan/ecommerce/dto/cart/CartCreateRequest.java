package com.pavan.ecommerce.dto.cart;

import lombok.Data;

@Data
public class CartCreateRequest {
    private Long productId;
    private Integer quantity;
}
