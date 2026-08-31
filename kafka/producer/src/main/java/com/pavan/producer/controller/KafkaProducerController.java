package com.pavan.producer.controller;

import com.pavan.producer.RiderLocation;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class KafkaProducerController {

    private final KafkaTemplate<String, RiderLocation> kafkaTemplate;

    public KafkaProducerController(KafkaTemplate<String, RiderLocation> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    };

    @PostMapping("/send")
    public String sendMessage(@RequestParam String message){
        RiderLocation location = new RiderLocation("rider1234", 25.33, 23.44);

        kafkaTemplate.send("my-topic-new", location);
        return "Message sent to topic: " + location.getRiderId();
    }
}
