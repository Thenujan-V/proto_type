package com.prototype.fileservice.service;

import java.util.Map;

public interface DownloadService {
    Map<String, Object> downloadFile(Integer fileId, String username, String token);
}
