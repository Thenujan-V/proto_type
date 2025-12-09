package com.prototype.cryptoservice.service;

import com.prototype.commonService.model.keyManagement.UserKey;

import java.util.Map;

public interface UserService {
    Map<String, Object> getUserKey(String userId, String token);

    UserKey userKeyMapper(Map<String, Object> userKeyResult);
}
