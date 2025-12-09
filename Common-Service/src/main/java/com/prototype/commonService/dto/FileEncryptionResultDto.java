package com.prototype.commonService.dto;

import lombok.*;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class FileEncryptionResultDto {
    private String encryptedAESKeyBase64;
    private String encryptedFileBytes;
    private byte[] iv;
}