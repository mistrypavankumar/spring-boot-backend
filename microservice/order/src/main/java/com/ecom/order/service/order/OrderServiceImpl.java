package com.ecom.order.service.order;

import com.ecom.order.dto.order.OrderCreatedEvent;
import com.ecom.order.dto.order.OrderItemDTO;
import com.ecom.order.dto.order.OrderResponse;
import com.ecom.order.modal.*;
import com.ecom.order.repository.CartRepository;
import com.ecom.order.repository.OrderRepository;
import com.ecom.order.service.cart.CartService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.aspectj.weaver.ast.Or;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private final CartRepository cartRepository;
    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.name}")
    private String exchangeName;

    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    @Transactional
    @Override
    public Optional<OrderResponse> createOrder(Long userId) {

        // validate cart
        List<Cart> cartList = cartRepository.findByUserId(userId);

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
                .userId(userId)
                .totalAmount(totalAmount)
                .build();

        order.setItems(orderItems(cartList, order));

        Order savedOrder = orderRepository.save(order);

        // clear cart
        cartService.clearCart(userId);

        // publish order created event
        OrderCreatedEvent orderCreatedEvent = OrderCreatedEvent.builder()
                .orderId(savedOrder.getId())
                .userId(savedOrder.getUserId())
                .totalAmount(savedOrder.getTotalAmount())
                .orderStatus(savedOrder.getStatus())
                .createdAt(savedOrder.getCreatedAt())
                .orderItems(mapToOrderItemDTOs(savedOrder.getItems()))
                .build();

        //send notification using rabbitmq template
        rabbitTemplate.convertAndSend(exchangeName, routingKey,
                orderCreatedEvent);

        return Optional.of(mapToOrderResponse(savedOrder));
    }

    private OrderResponse mapToOrderResponse(Order savedOrder) {
        return OrderResponse.builder()
                .id(savedOrder.getId())
                .totalAmount(savedOrder.getTotalAmount())
                .orderItems(mapToOrderItemDTOs(savedOrder.getItems()))
                .status(savedOrder.getStatus())
                .createdAt(savedOrder.getCreatedAt())
                .updatedAt(savedOrder.getUpdatedAt())
                .build();
    }

    private OrderItemDTO mapToOrderItemDTO(OrderItem orderItem) {
        return OrderItemDTO.builder()
                .id(orderItem.getId())
                .price(orderItem.getPrice())
                .productId(orderItem.getProductId())
                .quantity(orderItem.getQuantity())
                .subTotal(orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity())))
                .build();
    }

    private List<OrderItemDTO> mapToOrderItemDTOs(List<OrderItem> orderItems) {
        return orderItems.stream()
                .map(this::mapToOrderItemDTO)
                .collect(Collectors.toList());
    }

    private List<OrderItem> orderItems(List<Cart> cartList, Order order) {
        return cartList.stream()
                .map(item -> OrderItem.builder()
                        .productId(item.getProductId())
                        .price(item.getPrice())
                        .order(order)
                        .quantity(item.getQuantity())
                        .build()
                ).collect(Collectors.toList());
    }
}
