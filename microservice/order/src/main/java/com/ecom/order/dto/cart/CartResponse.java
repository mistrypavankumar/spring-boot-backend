package com.ecom.order.dto.cart;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class CartResponse {
    private Long  id;
    private Long productId;
    private String productName;
    private BigDecimal productPrice;
    private Integer totalQuantity;
    private BigDecimal totalPrice;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
