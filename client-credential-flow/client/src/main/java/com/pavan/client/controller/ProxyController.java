package com.pavan.client.controller;

import com.pavan.client.service.Service2Client;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProxyController {

    private final Service2Client client;

    public ProxyController(Service2Client client) {
        this.client = client;
    }

    @GetMapping("/proxy/data")
    public String fetchData(){
        return client.fetchData();
    }
}
