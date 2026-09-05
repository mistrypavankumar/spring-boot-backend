package com.pavan.client.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class Service2Client {
    private final RestTemplate restTemplate;
    private final OAuth2AuthorizedClientManager manager;

    @Value("${server2.url}")
    String server2Url;

    public Service2Client(RestTemplate restTemplate, OAuth2AuthorizedClientManager authorizedClientManager) {
        this.restTemplate = restTemplate;
        this.manager = authorizedClientManager;
    }

    public String fetchData(){
//        var authRequest = OAuth2AuthorizeRequest
//                .withClientRegistrationId("keycloak-client")
//                .principal("machine")
//                .build();
//
//        var client = manager.authorize(authRequest);
//        String token = client.getAccessToken().getTokenValue();
//
//        HttpHeaders headers = new HttpHeaders();
//        headers.setBearerAuth(token);
//
//        var res = restTemplate.exchange(server2Url + "/data", HttpMethod.GET, new HttpEntity<>(headers), String.class);
//        return res.getBody();

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String incomingToken = null;

        if(authentication instanceof JwtAuthenticationToken jwtAuthenticationToken) {
            incomingToken = jwtAuthenticationToken.getToken().getTokenValue();
        }

        HttpHeaders headers = new HttpHeaders();

        assert incomingToken != null;
        headers.setBearerAuth(incomingToken);

        var res = restTemplate.exchange(server2Url + "/data", HttpMethod.GET, new HttpEntity<>(headers), String.class);
        return res.getBody();
    }


}
