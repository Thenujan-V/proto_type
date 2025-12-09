package com.prototype.fileservice.service.serviceImpl;

import com.prototype.commonService.dto.FileDecryptionDto;
import com.prototype.commonService.dto.FileEncryptionDto;
import com.prototype.fileservice.service.CryptoService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class CryptoServiceImpl implements CryptoService {

    @LoadBalanced
    private final RestTemplate restTemplate;

    @Value("${services.crypto.encrypt}")
    private String encryptUrl;

    @Value("${services.crypto.decrypt}")
    private String decryptUrl;

    @Override
    public Map<String, Object> encryptAndStoreFile(FileEncryptionDto fileEncryptionDto, String token) {
        String url = encryptUrl + "/encrypt";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);

        HttpEntity<FileEncryptionDto> entity = new HttpEntity<>(fileEncryptionDto, headers);

        CompletableFuture<Map<String, Object>> completableTestFuture = CompletableFuture
                .supplyAsync(() -> restTemplate.exchange(
                        url,
                        HttpMethod.POST,
                        entity,
                        new ParameterizedTypeReference<Map<String, Object>>() {
                        }).getBody())
                .exceptionally((e) -> {
                    throw new RuntimeException("Error when encrypt the file.", e.getCause());
                });
        return completableTestFuture.join();
    }

    @Override
    public Map getDecryptedFileBytes(FileDecryptionDto fileDecryptionDto, String token) {
        String url = decryptUrl + "/decrypt";
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<FileDecryptionDto> entity = new HttpEntity<>(fileDecryptionDto, headers);

        CompletableFuture<Map> completableTestFuture = CompletableFuture
                .supplyAsync(() -> restTemplate.exchange(url, HttpMethod.POST, entity, Map.class).getBody())
                .exceptionally((e) -> {
                    throw new RuntimeException("Error when decrypt the file.", e.getCause());
                });
        return completableTestFuture.join();
    }
}
