package com.prototype.commonService.dto;

import lombok.*;

@AllArgsConstructor@NoArgsConstructor
@Builder@Getter@Setter
public class UserKeyData {
    private String userId;
    private String publicKeyBase64;
    private String keyStoreFile;
}
