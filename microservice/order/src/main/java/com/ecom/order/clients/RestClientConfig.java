package com.ecom.order.clients;

import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.loadbalancer.DeferringLoadBalancerInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@RequiredArgsConstructor
public class RestClientConfig {

    private final DeferringLoadBalancerInterceptor loadBalancerInterceptor;

    public RestClient.Builder getRestClientBuilder() {
        return RestClient.builder()
                .requestInterceptor(loadBalancerInterceptor);
    }
}
