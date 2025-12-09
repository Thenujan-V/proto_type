package com.prototype.fileservice.service.serviceImpl;

import com.prototype.commonService.dto.FileEncryptionDto;
import com.prototype.commonService.dto.FileUploadDto;
import com.prototype.commonService.model.file.FilesMetadata;
import com.prototype.fileservice.repository.FileMetadataRepository;
import com.prototype.fileservice.service.CryptoService;
import com.prototype.fileservice.service.UploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UploadServiceImpl implements UploadService {
    private final FileMetadataRepository fileMetadataRepository;
    private final CryptoService cryptoService;

    @Value("${location.document.path}")
    private String basePath;

    @Value("${location.archive.identity}")
    private String archiveIdentity;

    @Override
    public String saveMetaData(String filename, String username) {
        System.out.println("filename : "+ filename);
        System.out.println("username : "+ username);
        return filename;
    }

    @Override
    public Map<String, Object> storeFile(FileUploadDto dto, String username, String token, String session) {
        MultipartFile file = dto.getFile();
        String filename = StringUtils.cleanPath(file.getOriginalFilename());
        String encryptionType = dto.getEncryptionType();
        byte[] fileBytes = null;
        Map<String, Object> encryptionResult = null;
        try {
            fileBytes = file.getBytes();
            String baseLocation = buildArchivePath(username, session);
            File checkFilepath = new File(baseLocation);
            if(!checkFilepath.exists()){
                checkFilepath.mkdirs();
            }
            String location = checkFilepath.toString().replace("\\", "/") + "/" + filename;

            if(encryptionType.equals("NONE")){
                FilesMetadata savedData = saveFileMetaData(filename, location, username, false);
                storeFileWithoutEncryption(file, location);
                return Map.of(  "success", HttpStatus.OK,
                                "message", "Successfully stored file without encryption",
                                "data", savedData,
                                "encryptionTime", 0);
            }
            else if(encryptionType.equals("SYMMETRIC") || encryptionType.equals("HYBRID")){
                FilesMetadata savedData = saveFileMetaData(filename, location, username, true);
                FileEncryptionDto fileEncryptionDto = FileEncryptionDto.builder()
                        .fileBytes(fileBytes).encryptionType(encryptionType).fileId(savedData.getId())
                        .userId(username).location(location).build();
                Map<String, Object> cryptoResult = cryptoService.encryptAndStoreFile(fileEncryptionDto, token);

                Long encryptionTime = ((Number) cryptoResult.get("encryptionTime")).longValue();
                return Map.of("status", HttpStatus.OK,
                            "message", "Successfully stored file with encryption",
                            "encryptionType", encryptionType,
                            "encryptionTime", encryptionTime);
            }
            else {
                log.warn("There is no encryption type for the file: {}", encryptionType);
                throw new IllegalArgumentException("There is no encryption type for the file: " + encryptionType);
            }
        }catch (IOException e){
            log.error("Get file bytes -> Couldn't get file bytes. {}",e.getMessage());
            throw new RuntimeException("Get file bytes -> Couldn't get file bytes");
        }catch (Exception e){
            log.error("Store file -> Couldn't copy file in local. {}",e.getMessage());
            throw new RuntimeException("File upload failed: " + e.getMessage());
        }
    }

    private String buildArchivePath (String username, String session) {
        LocalDateTime currentDateTime = LocalDateTime.now();
        int randomDigits = (int) (Math.random() * 900000) + 100000;
        return basePath + "/" + archiveIdentity + "/" + username + "/"
                + currentDateTime.getYear() + "/" + currentDateTime.getMonthValue() + "/"
                + currentDateTime.getDayOfMonth() + "/" + currentDateTime.getHour() + "/" 
                + currentDateTime.getMinute() + "/" + session + "/" + currentDateTime.getSecond() + "/" + randomDigits;
    }
    private FilesMetadata saveFileMetaData(String filename, String location, String username, boolean isEncrypted) {
        FilesMetadata filesMetadata = FilesMetadata.builder()
                .fileName(filename).location(location)
                .isEncrypted(isEncrypted ? "1" : "0")
                .username(username).createdAt(LocalDateTime.now()).build();
        return fileMetadataRepository.save(filesMetadata);
    }

    private void storeFileWithoutEncryption(MultipartFile file, String filepath) throws Exception{
        Path basePath = Paths.get("/");
        try{
            String fileName = StringUtils.cleanPath(file.getOriginalFilename());
            if (fileName.contains("..")) {
                throw new Exception("Sorry! Filename contains invalid path sequence " + fileName);
            }
            Path location = basePath.resolve(filepath).normalize();
            Files.copy(file.getInputStream(), location, StandardCopyOption.REPLACE_EXISTING);
        }catch (IllegalStateException e) {
            throw new Exception("IllegalStateException: " + e.getMessage());
        } catch (IOException e) {
            e.printStackTrace();
            throw new Exception("IOException: " + e.getMessage());
        } catch (Exception e) {
            throw new Exception("Sorry! Filename contains invalid path sequence ");
        }

    }
}
