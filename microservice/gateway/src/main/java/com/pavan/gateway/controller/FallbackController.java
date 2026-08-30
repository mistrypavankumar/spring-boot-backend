package com.pavan.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/products")
    public ResponseEntity<List<String>> productFallback() {
        return fallbackResponse("Product");
    }

    @GetMapping("/users")
    public ResponseEntity<List<String>> userFallback() {
        return fallbackResponse("User");
    }

    private ResponseEntity<List<String>> fallbackResponse(String serviceName){
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(Collections.singletonList(serviceName + " service unavailable. Please try again later."));
    }
}
