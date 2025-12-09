package com.prototype.fileservice.service.serviceImpl;

import com.prototype.commonService.model.timeLogs.EncryptionTimeLog;
import com.prototype.fileservice.repository.EncryptionTimeLogRepository;
import com.prototype.fileservice.service.EncryptionTimeLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class EncryptionTimeLogServiceImpl implements EncryptionTimeLogService {

    private final EncryptionTimeLogRepository encryptionTimeLogRepository;

    @Override
    public void save(EncryptionTimeLog encryptionTimeLog) {
        encryptionTimeLogRepository.save(encryptionTimeLog);
    }
}
