package com.prototype.commonService.model.file;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor@NoArgsConstructor
@Builder@Getter@Setter
@Table(name = "files_metadata")
public class FilesMetadata {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "filename", nullable = false)
    private String fileName;

    @Column(name = "location", nullable = false)
    private String location;

    @Column(name = "is_encrypted", nullable = false)
    private String isEncrypted;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}
