package com.ecom.order.dto.cart;

import lombok.Data;

@Data
public class CartCreateRequest {
    private Long productId;
    private Integer quantity;
}
