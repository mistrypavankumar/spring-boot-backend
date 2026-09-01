package com.pavan.consumer;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.function.Consumer;

@Configuration
public class KafkaConsumerStream {
    @Bean
    public Consumer<RiderLocation> processRiderLocation() {
        return location -> {
            System.out.println("Processing rider location: " + location + " - " + location.getRiderId() + " - " + location.getLatitude());
        };
    }

    @Bean
    public Consumer<String> processRiderStatus(){
        return status -> {
            System.out.println("Processing rider status: " + status);
        };
    }
}
