package com.pavan.ecommerce.service.order;

import com.pavan.ecommerce.dto.order.OrderItemDTO;
import com.pavan.ecommerce.dto.order.OrderResponse;
import com.pavan.ecommerce.model.*;
import com.pavan.ecommerce.repository.CartRepository;
import com.pavan.ecommerce.repository.OrderRepository;
import com.pavan.ecommerce.repository.UserRepository;
import com.pavan.ecommerce.service.cart.CartService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final CartService cartService;

    @Transactional
    @Override
    public Optional<OrderResponse> createOrder(String userId) {
        // validate user
        Optional<User> optionalUser = userRepository.findById(Long.valueOf(userId));

        if(optionalUser.isEmpty()) {
            return Optional.empty();
        }

        User user = optionalUser.get();

        // validate cart
        List<Cart> cartList = cartRepository.findByUser(user);

        if(cartList.isEmpty()) {
            return Optional.empty();
        }


        // Calculate totalAmount
        BigDecimal totalAmount =  cartList.stream()
                .map(Cart::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // create order
        Order order = Order.builder()
                .status(OrderStatus.CONFIRMED)
                .user(user)
                .totalAmount(totalAmount)
                .build();

        order.setItems(orderItems(cartList, order));

        Order savedOrder = orderRepository.save(order);

        // clear cart
        cartService.clearCart(userId);

        return Optional.of(mapToOrderResponse(savedOrder));
    }

    private OrderResponse mapToOrderResponse(Order savedOrder) {
        return OrderResponse.builder()
                .id(savedOrder.getId())
                .totalAmount(savedOrder.getTotalAmount())
                .orderItems(savedOrder.getItems().stream()
                        .map(this::mapToOrderItemDTO)
                        .collect(Collectors.toList()))
                .status(savedOrder.getStatus())
                .createdAt(savedOrder.getCreatedAt())
                .updatedAt(savedOrder.getUpdatedAt())
                .build();
    }

    private OrderItemDTO mapToOrderItemDTO(OrderItem orderItem) {
        return OrderItemDTO.builder()
                .id(orderItem.getId())
                .price(orderItem.getPrice())
                .productId(orderItem.getProduct().getId())
                .quantity(orderItem.getQuantity())
                .subTotal(orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity())))
                .build();
    }

    private List<OrderItem> orderItems(List<Cart> cartList, Order order) {
        return cartList.stream()
                .map(item -> OrderItem.builder()
                        .product(item.getProduct())
                        .price(item.getPrice())
                        .order(order)
                        .quantity(item.getQuantity())
                        .build()
                ).collect(Collectors.toList());
    }
}
