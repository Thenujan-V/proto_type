package com.prototype.fileservice.service;

import com.prototype.commonService.dto.FileDecryptionDto;
import com.prototype.commonService.dto.FileEncryptionDto;

import java.util.Map;

public interface CryptoService {
    public Map<String, Object> encryptAndStoreFile(FileEncryptionDto fileEncryptionDto, String token);

    public Map<String, Object> getDecryptedFileBytes(FileDecryptionDto fileDecryptionDto, String token);
}
