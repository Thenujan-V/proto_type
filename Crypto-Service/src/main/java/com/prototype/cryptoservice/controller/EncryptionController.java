package com.prototype.cryptoservice.controller;


import com.prototype.commonService.dto.FileEncryptionDto;
import com.prototype.cryptoservice.service.EncryprionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/encrypt-crypto")
@RequiredArgsConstructor
@Slf4j
public class EncryptionController {
    private final EncryprionService encryprionService;

    @PostMapping("/encrypt")
    public Map<String, Object> encryptFile(@RequestBody FileEncryptionDto dto, @RequestHeader("Authorization") String token) {
        Map<String, Object> encryptedFile = null;
        try{
            encryptedFile = encryprionService.encryptFile(dto, token);
        }catch (Exception e){
            log.error("Encrypt file -> failed to encrypt: {}" ,e.getMessage());
        }
        return encryptedFile;
    }
}
