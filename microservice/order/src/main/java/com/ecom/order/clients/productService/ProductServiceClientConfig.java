package com.ecom.order.clients.productService;

import com.ecom.order.clients.RestClientConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.loadbalancer.DeferringLoadBalancerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
@RequiredArgsConstructor
public class ProductServiceClientConfig {

    private final RestClientConfig restClientConfig;

    @Bean
    public ProductServiceClient productServiceClient() {
        RestClient client = restClientConfig.getRestClientBuilder()
                .baseUrl("http://product-service")
                .build();

        RestClientAdapter adapter = RestClientAdapter.create(client);
        HttpServiceProxyFactory factory =  HttpServiceProxyFactory.builderFor(adapter).build();

        return factory.createClient(ProductServiceClient.class);
    }
}
