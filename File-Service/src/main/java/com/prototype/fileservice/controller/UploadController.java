package com.prototype.fileservice.controller;

import com.prototype.commonService.dto.FileUploadDto;
import com.prototype.commonService.model.timeLogs.EncryptionTimeLog;
import com.prototype.fileservice.service.EncryptionTimeLogService;
import com.prototype.fileservice.service.UploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
@Slf4j
public class UploadController {
    private final UploadService uploadService;
    private final EncryptionTimeLogService encryptionTimeLogService;

    @PostMapping("/hello")
    public String fileUpload(@RequestParam("filename") String filename, @RequestParam("username") String username) {
        return uploadService.saveMetaData(filename, username);
    }

    @PostMapping(value = "/upload-file", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> uploadFile(@RequestPart("file") MultipartFile file,
                                                          @RequestPart("encryptionType") String encryptionType,
                                                          @RequestParam("username") String username,
                                                          @RequestParam("session") String session,
                                                          @RequestHeader("Authorization") String token) {
        FileUploadDto dto = FileUploadDto.builder()
                .file(file).encryptionType(encryptionType).build();
        try{
            Long start = System.nanoTime();
            Map<String, Object> result = uploadService.storeFile(dto, username, token, session);
            Long end = System.nanoTime();
            Long encryptionAndStoredTime = (end - start) / 1000000;
            log.info("UploadFile -> Encryption And Store File Time In ms : " + encryptionAndStoredTime);

            Long fileSize = Math.round(file.getSize() / 1024.0 * 1024.0);
            String filename = file.getOriginalFilename();
            String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
            EncryptionTimeLog encryptionTimeLog = EncryptionTimeLog.builder()
                    .encryptionType((String) result.get("encryptionType"))
                    .filesize(fileSize)
                    .timeForApi(encryptionAndStoredTime)
                    .timeForAlgorithm((Long) result.get("encryptionTime"))
                    .extension(extension)
                    .build();
            encryptionTimeLogService.save(encryptionTimeLog);
            return ResponseEntity.ok(result);
        }catch (RuntimeException ex){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("Error", ex.getMessage()));
        }
    }
}
