package com.pavan.consumer.restclient.controller;


import com.pavan.consumer.restclient.service.RestClientProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;


@RestController
@RequestMapping("/api/rest-client")
@RequiredArgsConstructor
public class RestClientController {

    private final RestClientProvider restClientProvider;


    @GetMapping("/instance")
    public String getInstance(){
//        RestClient restClient = RestClient.create();
//
//        return restClient.get()
//                .uri("http://localhost:8081/instance-info")
//                .retrieve()
//                .body(String.class);

        return restClientProvider.getInstanceInfo();
    }
}
