package com.prototype.fileservice.service;

import com.prototype.commonService.dto.FileUploadDto;

import java.util.Map;

public interface UploadService {
    String saveMetaData(String filename, String username);

    Map<String, Object> storeFile(FileUploadDto dto, String username, String token, String session);
}
