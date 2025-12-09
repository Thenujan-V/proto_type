package com.prototype.commonService.dto;

import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class FileUploadDto {
    private MultipartFile file;
    private String encryptionType; //NONE, SYMMETRIC, HYBRID
}
