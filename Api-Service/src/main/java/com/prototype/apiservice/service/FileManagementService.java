package com.prototype.apiservice.service;

import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

public interface FileManagementService {
    String fileUpload(String filename, String usernameFromToken, String token);

    String storeFile(MultipartFile file, String encryptionType, String username, String token, String sessionIdFromToken);

    ResponseEntity<byte[]> downloadFile(Integer fileId, String usernameFromToken, String jwt);
}
