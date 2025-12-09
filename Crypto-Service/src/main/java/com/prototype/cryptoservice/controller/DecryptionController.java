package com.prototype.cryptoservice.controller;


import com.prototype.commonService.dto.FileDecryptionDto;
import com.prototype.cryptoservice.service.DecryptionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/decrypt-crypto")
@RequiredArgsConstructor
@Slf4j
public class DecryptionController {
    private final DecryptionService decryptionService;

    @PostMapping("/decrypt")
    public Map<String, Object> encryptFile(@RequestBody FileDecryptionDto dto, @RequestHeader("Authorization") String token) {
        Map<String, Object> decryptedFileResult = null;
        try{
            decryptedFileResult = decryptionService.getDecryptedFileByte(dto, token);
        }catch (Exception e){
            log.error("Encrypt file -> failed to encrypt: {}" ,e.getMessage());
        }
        return decryptedFileResult;
    }
}
