package com.prototype.fileservice.repository;

import com.prototype.commonService.model.timeLogs.DecryptionTimeLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DecryptionTimeLogRepository extends JpaRepository<DecryptionTimeLog, Long> {
}
