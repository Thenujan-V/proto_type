package com.prototype.commonService.dto;

import lombok.*;

@AllArgsConstructor@NoArgsConstructor
@Builder@Getter@Setter
public class FileEncryptionDto {
    private byte[] fileBytes;
    private String userId;
    private Long fileId;
    private String encryptionType;
    private String location;
}
