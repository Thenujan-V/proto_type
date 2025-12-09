package com.prototype.fileservice.repository;

import com.prototype.commonService.model.timeLogs.EncryptionTimeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EncryptionTimeLogRepository extends JpaRepository<EncryptionTimeLog, Long> {
}
