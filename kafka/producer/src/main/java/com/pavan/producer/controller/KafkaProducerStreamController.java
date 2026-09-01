package com.pavan.producer.controller;

import com.pavan.producer.RiderLocation;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Supplier;

@Configuration
public class KafkaProducerStreamController {

    @Bean
    public Supplier<RiderLocation> riderLocationSupplier(){
        return () -> {
            RiderLocation location = new RiderLocation("rider123", 12.3, 33.44);
            System.out.println("Rider location: " + location);
            return location;
        };
    }

}
