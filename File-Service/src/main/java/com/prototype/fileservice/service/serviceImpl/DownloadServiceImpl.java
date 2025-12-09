package com.prototype.fileservice.service.serviceImpl;

import com.prototype.commonService.dto.FileDecryptionDto;
import com.prototype.commonService.model.file.FilesMetadata;
import com.prototype.fileservice.repository.FileMetadataRepository;
import com.prototype.fileservice.service.CryptoService;
import com.prototype.fileservice.service.DownloadService;
import jakarta.ws.rs.NotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.Map;
import java.util.Optional;

@Service
@AllArgsConstructor
public class DownloadServiceImpl implements DownloadService {
    private final FileMetadataRepository metadataRepository;
    private final CryptoService cryptoService;

//    @Value("${location.document.path}")
//    private String basePath;
//
//    @Value("${location.archive.identity}")
//    private String archiveIdentity;

    @Override
    public Map<String, Object> downloadFile(Integer fileId, String username, String token) {
        Optional<FilesMetadata> existingFile = metadataRepository.findById(Long.valueOf(fileId));
        Long decryptionTime;
        String decryptionType;
        Long fileSize;
        String extension;
        if(!existingFile.isPresent()) {
            throw new NotFoundException("File not found for this id : " + fileId);
        }
        else{
            FilesMetadata fileMetadata = existingFile.get();
            FileDecryptionDto fileDecryptionDto = FileDecryptionDto.builder()
                    .fileId(fileId).username(fileMetadata.getUsername())
                    .location(fileMetadata.getLocation()).filename(fileMetadata.getFileName())
                    .build();
            Map<String, Object> decryptFileResult = cryptoService.getDecryptedFileBytes(fileDecryptionDto, token);
            decryptionTime = ((Number) decryptFileResult.get("decryptionTime")).longValue();
            decryptionType = (String) decryptFileResult.get("encryptionType");
            fileSize =  (Long) decryptFileResult.get("fileSize");
            extension = fileMetadata.getFileName().substring(fileMetadata.getFileName().lastIndexOf(".") + 1);
        }
        return Map.of("status", HttpStatus.OK.value(),
                "decryptionTime", decryptionTime,
                "decryptionType", decryptionType,
                "fileSize", fileSize,
                "extension", extension
        );
    }
}
