package com.prototype.cryptoservice.service.serviceImpl;

import com.prototype.commonService.model.keyManagement.UserKey;
import com.prototype.cryptoservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    @LoadBalanced
    private final RestTemplate restTemplate;

    @Value("${services.user.user-key}")
    private String userKeyUrl;

    @Override
    public Map<String, Object> getUserKey(String userId, String token) {
        String url = userKeyUrl + "/key?" + "username" + "=" + userId;
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        CompletableFuture<ResponseEntity<Map>> completableTestFuture = CompletableFuture
                .supplyAsync(() -> restTemplate.exchange(url, HttpMethod.GET, entity, Map.class))
                .exceptionally((e) -> {
                    throw new RuntimeException("Error when get user key.", e.getCause());
                });
        ResponseEntity<Map> responseEntity = completableTestFuture.join();
        if (responseEntity.getStatusCode().is2xxSuccessful()) {
            return responseEntity.getBody();
        } else {
            throw new RuntimeException("Failed to get user key, status: " + responseEntity.getStatusCode());
        }
    }

    @Override
    public UserKey userKeyMapper(Map<String, Object> userKeyResult){
        UserKey userKeyData = new UserKey();
        userKeyData.setId(Long.valueOf((Integer) userKeyResult.get("id")));
        userKeyData.setUserId((String) userKeyResult.get("userId"));
        userKeyData.setPublicKey((String) userKeyResult.get("publicKey"));
        userKeyData.setAlias((String) userKeyResult.get("alias"));
        userKeyData.setFileName((String) userKeyResult.get("fileName"));
        userKeyData.setKeyType((String) userKeyResult.get("keyType"));
        userKeyData.setCreatedAt(LocalDateTime.parse((String) userKeyResult.get("createdAt")));

        return userKeyData;
    }

}
