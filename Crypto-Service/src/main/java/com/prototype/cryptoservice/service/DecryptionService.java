package com.prototype.cryptoservice.service;

import com.prototype.commonService.dto.FileDecryptionDto;
import com.prototype.commonService.model.keyManagement.FileSecurityKey;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;

public interface DecryptionService {
    Map<String, Object> getDecryptedFileByte(FileDecryptionDto dto, String token) throws Exception;

//    Path storeTempFiles(byte[] decryptedBytes, String filename, String username) throws IOException;
}
