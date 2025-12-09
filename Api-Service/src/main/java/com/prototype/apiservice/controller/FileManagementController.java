package com.prototype.apiservice.controller;

import com.prototype.apiservice.service.FileManagementService;
import com.prototype.apiservice.utils.TokenUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/file")
public class FileManagementController {
    private final FileManagementService fileManagementService;

    @PostMapping("/upload/{filename}")
    public String upload(@PathVariable("filename") String filename, @RequestHeader("Authorization") String jwt) {
        return fileManagementService.fileUpload(filename, TokenUtil.getUsernameFromToken(), jwt);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadFile(@RequestPart("file") MultipartFile file,
                                             @RequestPart("encryptionType") String encryptionType,
                                             @RequestHeader("Authorization") String jwt) {
        String storedData = fileManagementService.storeFile(file, encryptionType, TokenUtil.getUsernameFromToken(), jwt, TokenUtil.getSessionIdFromToken());
        return ResponseEntity.ok(storedData);
    }

    @GetMapping(value = "/download")
    public ResponseEntity<byte[]> downloadFile(@RequestParam("fileId") Integer fileId,
                                               @RequestHeader("Authorization") String jwt) {
        ResponseEntity<byte[]> reqFile = fileManagementService.downloadFile(fileId, TokenUtil.getUsernameFromToken(), jwt);
        return ResponseEntity.status(reqFile.getStatusCode())
                .headers(reqFile.getHeaders())
                .body(reqFile.getBody());
    }
}