package com.prototype.fileservice.repository;

import com.prototype.commonService.model.file.FilesMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FileMetadataRepository extends JpaRepository<FilesMetadata, Long> {
}
