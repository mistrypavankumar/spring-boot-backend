package com.pavan.notification.service.consumer;

import com.pavan.notification.dto.order.OrderCreatedEvent;
import com.pavan.notification.dto.order.OrderStatus;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OrderEventConsumer {

    @RabbitListener(queues = "${rabbitmq.queue.name}")
    public void handleOrderEvent(OrderCreatedEvent orderEvent) {
        System.out.println("Received order event " + orderEvent);

        long orderId = orderEvent.getOrderId();
        OrderStatus status = orderEvent.getOrderStatus();

        System.out.println("Received order event with orderId: " + orderId + ", status: " + status);

        // here we can do
        //1. update database
        //2. Send Email
        //3. Send Notification
        //4. Generate Invoice
        //5. Send Seller Notification
    }
}
