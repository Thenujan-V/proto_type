package com.prototype.commonService.model.keyManagement;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor@NoArgsConstructor
@Builder@Getter@Setter
@Table(name = "user_key_manager")
public class UserKey {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Lob
    @Column(name = "public_key", nullable = false, columnDefinition = "LONGTEXT")
    private String publicKey;

    @Column(name = "alias", nullable = false)
    private String alias;

    @Column(name = "file_name", nullable = false) //file name for specific user's key storing file
    private String fileName;

    @Column(name = "key_type", nullable = false) //RSA_PUBLIC
    private String keyType;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
