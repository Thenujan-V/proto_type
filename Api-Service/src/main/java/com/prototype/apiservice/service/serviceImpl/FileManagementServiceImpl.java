package com.prototype.apiservice.service.serviceImpl;

import com.prototype.apiservice.service.FileManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.*;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class FileManagementServiceImpl implements FileManagementService {

    @LoadBalanced
    private final RestTemplate restTemplate;

    @Value("${services.file.upload-url}")
    private String uploadFileUrl;

    @Value("${services.file.download-url}")
    private String downloadFileUrl;

    @Override
    public String fileUpload(String filename, String usernameFromToken, String token) {
        String url = uploadFileUrl + "/hello?" + "filename" + "=" + filename + "&"
                    + "username" + "=" + usernameFromToken;
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        return CompletableFuture.supplyAsync(() ->
                restTemplate.exchange(url, HttpMethod.POST, entity, String.class).getBody()).join();
    }

    @Override
    public String storeFile(MultipartFile file, String encryptionType, String username, String token, String sessionIdFromToken) {
        System.out.println("test 2");
        String url = uploadFileUrl + "/upload-file?"
                + "username" + "=" + username
                + "&"
                + "session" + "=" + sessionIdFromToken;

        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultipartBodyBuilder body = new MultipartBodyBuilder();
        body.part("file", file.getResource());
        body.part("encryptionType", encryptionType);

        HttpEntity<MultiValueMap<String, HttpEntity<?>>> requestEntity = new HttpEntity<>(body.build(), headers);
        System.out.println("test 3");
        return CompletableFuture.supplyAsync(() ->
                restTemplate.exchange(url, HttpMethod.POST, requestEntity, String.class).getBody()).join();
    }

    @Override
    public ResponseEntity<byte[]> downloadFile(Integer fileId, String username, String jwt) {
        String url = downloadFileUrl + "/download-file?"
                + "fileId" + "=" + fileId + "&"
                + "username" + "=" + username;
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", jwt);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        return restTemplate.exchange(url, HttpMethod.GET, entity, byte[].class);
    }
}
