package com.prototype.fileservice.controller;

import com.prototype.commonService.model.timeLogs.DecryptionTimeLog;
import com.prototype.fileservice.service.DecryptionTimeLogService;
import com.prototype.fileservice.service.DownloadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/download")
@RequiredArgsConstructor
@Slf4j
public class DownloadController {
    private final DownloadService downloadService;
    private DecryptionTimeLogService decryptionTimeLogService;

    @GetMapping(value = "/download-file")
    public ResponseEntity<Object> getFile(@RequestParam("fileId") Integer fileId,
                                             @RequestParam("username") String username,
                                             @RequestHeader("Authorization") String token) {
        try{
            Long start = System.nanoTime();
            Map<String, Object> result = downloadService.downloadFile(fileId, username, token);
            Long end = System.nanoTime();
            Long decryptionAndStoredTime = (end - start) / 1000000;
            log.info("DownloadFile -> Decryption And Store File Time In ms : " + decryptionAndStoredTime);

            DecryptionTimeLog decryptionTimeLog = DecryptionTimeLog.builder()
                    .encryptionType((String) result.get("encryptionType"))
                    .filesize((Long) result.get("fileSize"))
                    .timeForAlgorithm((Long) result.get("decryptionTime"))
                    .timeForApi(decryptionAndStoredTime)
                    .extension((String) result.get("extension"))
                    .build();
            decryptionTimeLogService.save(decryptionTimeLog);
            return ResponseEntity.status(HttpStatus.OK).body(result.get("decryptedFilepath"));
        }catch (Exception ex){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }
}
