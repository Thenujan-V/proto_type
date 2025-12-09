package com.prototype.cryptoservice.service;

import com.prototype.commonService.dto.FileEncryptionDto;

import java.util.Map;

public interface EncryprionService {
    Map<String, Object> encryptFile(FileEncryptionDto dto, String token);

}
