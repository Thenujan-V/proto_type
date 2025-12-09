package com.prototype.commonService.dto;

import lombok.*;

@AllArgsConstructor@NoArgsConstructor
@Builder
@Setter@Getter
public class FileDecryptionDto {
    private String username;
    private String location;
    private String filename;
    private Integer fileId;
    private String encryptionType; //SYMMETRIC AND HYBRID
}
