package com.pavan.gateway.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.filter.ratelimit.RedisRateLimiter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import reactor.core.publisher.Mono;

import java.util.Objects;

@Configuration
public class GatewayConfig {


    @Bean
    public RedisRateLimiter redisRateLimiter(){
//        return new RedisRateLimiter(10,20,1);
        return new RedisRateLimiter(10,20,1);
    }

    @Bean
    public KeyResolver hostNameKeyResolver() {
        return exchange -> Mono.just(
                Objects.requireNonNull(exchange.getRequest().getRemoteAddress()).getHostName());
    }

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("eureka-server-static", r -> r
                        .path("/eureka/**")
                        .filters(f -> f.rewritePath("/eureka/main", "/"))
                        .uri("http://localhost:8761"))
                .route("eureka", r -> r
                        .path("/eureka/main")
                        .filters(f -> f.rewritePath("/eureka/main", "/"))
                        .uri("http://localhost:8761"))
                .route("order-service", r -> r
                        .path("/api/orders/**", "/api/cart/**")
//                        .filters(f -> f.rewritePath("/(?<segment>/?.*)", "/api/${segment}"))
                        .filters(f -> f.requestRateLimiter(config -> config
                                .setRateLimiter(redisRateLimiter())
                                .setKeyResolver(hostNameKeyResolver())
                        ))
                        .uri("lb://ORDER-SERVICE"))

                .route("user-service", r -> r
                        .path("/api/users/**")
//                        .filters(f -> f.rewritePath("/users(?<segment>/?.*)", "/api/users${segment}"))
                        .filters(f -> f.circuitBreaker(config -> config
                                .setName("ecomBreaker")
                                .setFallbackUri("forward:/fallback/users")))
                        .uri("lb://USER-SERVICE"))

                .route("product-service", r -> r
                        .path("/api/products/**")
//                        .filters(f -> f.rewritePath("/products(?<segment>/?.*)", "/api/products${segment}"))
                                .filters(f -> f
                                        .retry(retryConfig -> retryConfig
                                                .setRetries(10)
                                                .setMethods(HttpMethod.GET)
                                        )
                                        .requestRateLimiter(config -> config
                                                .setRateLimiter(redisRateLimiter())
                                                .setKeyResolver(hostNameKeyResolver())
                                        )
                                        .circuitBreaker(config -> config
                                        .setName("ecomBreaker")
                                        .setFallbackUri("forward:/fallback/products")))
                        .uri("lb://PRODUCT-SERVICE")
                ).build();
    }
}
