package com.ecom.user.service.keyclock;

import com.ecom.user.dto.user.UserRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class KeyClockAdminServiceImpl implements KeyClockAdminService {


    @Value("${keyclock.admin.username}")
    private String adminUsername;

    @Value("${keyclock.admin.password}")
    private String adminPassword;

    @Value("${keyclock.admin.server.token-url}")
    private String keyClockAdminServerTokenUrl;

    @Value("${keyclock.admin.server.user-create-url}")
    private String keyClockAdminCreateUserUrl;

    @Value("${keyclock.admin.realm}")
    private String realm;

    @Value("${keyclock.admin.client-id}")
    private String clientId;


    private final RestTemplate restTemplate = new RestTemplate();


    @Override
    public String getAdminAccessToken() {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add("username", adminUsername);
        params.add("password", adminPassword);
        params.add("realm", realm);
        params.add("client_id", clientId);
        params.add("grant_type", "password");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);

        ResponseEntity<Map> response = restTemplate.postForEntity(keyClockAdminServerTokenUrl, request, Map.class);

        return response.getBody().get("access_token").toString();
    }


    @Override
    public String createUser(String token, UserRequest userRequest) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        Map<String, Object> userPayload = new HashMap<>();
        userPayload.put("username", userRequest.getUsername());
        userPayload.put("email", userRequest.getEmail());
        userPayload.put("enabled", true);
        userPayload.put("firstName", userRequest.getFirstName());
        userPayload.put("lastName", userRequest.getLastName());

        Map<String, Object> credential = new HashMap<>();
        credential.put("type", "password");
        credential.put("value", userRequest.getPassword());
        credential.put("temporary", false);

        userPayload.put("credentials", List.of(credential));

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(userPayload, headers);
        ResponseEntity<Map> response = restTemplate.postForEntity(
                keyClockAdminCreateUserUrl,
                request,
                Map.class);

        if(!HttpStatus.CREATED.equals(response.getStatusCode())) {
            throw new RuntimeException("Failed to create user in keyclock " + response.getBody());
        }

        // Extract user id
        URI location = response.getHeaders().getLocation();

        if(location == null) {
            throw new RuntimeException("Keyclock did not return location header" + response.getBody());
        }

        String path = location.getPath();
        return path.substring(path.lastIndexOf("/") + 1);
    }
}
