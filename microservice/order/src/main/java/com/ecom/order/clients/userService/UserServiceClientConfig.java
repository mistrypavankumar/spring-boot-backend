package com.ecom.order.clients.userService;

import com.ecom.order.clients.RestClientConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.support.RestClientAdapter;
import org.springframework.web.service.invoker.HttpServiceProxyFactory;

@Configuration
@RequiredArgsConstructor
public class UserServiceClientConfig {

    private final RestClientConfig restClientConfig;


    @Bean
    public UserServiceClient userServiceClient() {
        RestClient client = restClientConfig.getRestClientBuilder()
                .baseUrl("http://user-service")
                .build();
        RestClientAdapter adapter = RestClientAdapter.create(client);
        HttpServiceProxyFactory factory = HttpServiceProxyFactory.builderFor(adapter).build();
        return factory.createClient(UserServiceClient.class);
    }

}
