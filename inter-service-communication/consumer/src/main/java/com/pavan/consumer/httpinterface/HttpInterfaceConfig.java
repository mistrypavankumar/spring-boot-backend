package com.pavan.consumer.httpinterface;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.support.WebClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
public class HttpInterfaceConfig {

    @Bean
    public HttpInterfaceProvider webClientInterfaceProvider() {
        WebClient webClient = WebClient
                .builder()
                .baseUrl("http://localhost:8081")
                .build();

        WebClientAdapter adapter = WebClientAdapter.create(webClient);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();

        HttpInterfaceProvider service = factory.createClient(HttpInterfaceProvider.class);
        return service;
    }
}
