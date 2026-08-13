package com.ecom.order.service.order;

import com.ecom.order.dto.order.OrderResponse;

import java.util.Optional;

public interface OrderService {
    Optional<OrderResponse> createOrder(Long userId);
}
