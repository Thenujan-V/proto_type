package com.prototype.cryptoservice.repository;

import com.prototype.commonService.model.keyManagement.FileSecurityKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileSecurityKeyRepository extends JpaRepository<FileSecurityKey, Long> {
    FileSecurityKey findByFile(Integer file);
}
