package com.prototype.commonService.model.timeLogs;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
@Table(name = "encryption_time_log")
public class EncryptionTimeLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long filesize;
    private String encryptionType;
    private Long timeForAlgorithm;
    private Long timeForApi;
    private String extension;
    private LocalDateTime createdAt = LocalDateTime.now();
}
