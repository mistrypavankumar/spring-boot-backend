package com.pavan.ecommerce.service.order;

import com.pavan.ecommerce.dto.order.OrderResponse;

import java.util.Optional;

public interface OrderService {
    Optional<OrderResponse> createOrder(String userId);
}
