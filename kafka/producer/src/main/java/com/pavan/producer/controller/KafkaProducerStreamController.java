package com.pavan.producer.controller;

import com.pavan.producer.RiderLocation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.util.MimeTypeUtils;

import java.util.Random;
import java.util.UUID;
import java.util.function.Supplier;

@Configuration
public class KafkaProducerStreamController {

    @Bean
    public Supplier<RiderLocation> riderLocationSupplier(){
        return () -> {
            String riderId = UUID.randomUUID().toString();
            RiderLocation location = new RiderLocation(riderId, 12.3, 33.44);
            System.out.println("Rider location: " + location);
            return location;
        };
    }

    @Bean
    public Supplier<Message<String>> sendRiderStatus(){
        return () -> {
            String riderId = UUID.randomUUID().toString();
            String status = Math.random() > 0.5 ? "Ride Started" :  "Ride Completed";
            System.out.println(riderId + ":" + status);
            return MessageBuilder.withPayload(riderId + ":" + status)
                    .setHeader(KafkaHeaders.KEY, riderId.getBytes())
                    .setHeader(MessageHeaders.CONTENT_TYPE, MimeTypeUtils.TEXT_PLAIN)
                    .build();
        };
    }

}
