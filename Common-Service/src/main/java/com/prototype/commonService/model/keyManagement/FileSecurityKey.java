package com.prototype.commonService.model.keyManagement;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor@NoArgsConstructor
@Builder@Getter@Setter
@Table(name = "file_security_keys")
public class FileSecurityKey {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "file_id", nullable = false)
    private Integer file;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Lob
    @Column(name = "wrapped_key", nullable = false, columnDefinition = "LONGTEXT")
    private String wrappedKey;

    @Lob
    @Column(name = "iv", nullable = false, columnDefinition = "LONGTEXT")
    private String iv;

    @Column(name = "encryption_type", nullable = false)
    private String encryptionType;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
