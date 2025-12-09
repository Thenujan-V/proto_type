package com.prototype.fileservice.service.serviceImpl;

import com.prototype.commonService.model.timeLogs.DecryptionTimeLog;
import com.prototype.fileservice.repository.DecryptionTimeLogRepository;
import com.prototype.fileservice.service.DecryptionTimeLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DecryptionTimeLogServiceImpl implements DecryptionTimeLogService {
    private final DecryptionTimeLogRepository decryptionTimeLogRepository;
    @Override
    public void save(DecryptionTimeLog decryptionTimeLog) {
        decryptionTimeLogRepository.save(decryptionTimeLog);
    }
}
