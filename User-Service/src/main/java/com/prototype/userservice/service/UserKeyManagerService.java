package com.prototype.userservice.service;

import com.prototype.commonService.model.keyManagement.UserKey;

public interface UserKeyManagerService {
    UserKey generateAndStoreKey(String username);

    com.prototype.commonService.model.keyManagement.UserKey fetchData(String username);
}
