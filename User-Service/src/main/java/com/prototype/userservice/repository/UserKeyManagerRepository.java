package com.prototype.userservice.repository;

import com.prototype.commonService.model.keyManagement.UserKey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserKeyManagerRepository extends JpaRepository<UserKey, Long> {
    Optional<UserKey> findByUserId(String username);
}
