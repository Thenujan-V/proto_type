package com.prototype.cryptoservice.service.serviceImpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prototype.commonService.dto.FileEncryptionDto;
import com.prototype.commonService.dto.FileEncryptionResultDto;
import com.prototype.commonService.model.keyManagement.FileSecurityKey;
import com.prototype.commonService.model.keyManagement.UserKey;
import com.prototype.commonService.utils.CryptoUtils;
import com.prototype.commonService.utils.RSAKeyUtils;
import com.prototype.cryptoservice.repository.FileSecurityKeyRepository;
import com.prototype.cryptoservice.service.EncryprionService;
import com.prototype.cryptoservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.io.FileOutputStream;
import java.io.IOException;
import java.security.PublicKey;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class EncryprionServiceImpl implements EncryprionService {
    private final FileSecurityKeyRepository securityKeyRepository;
    private final UserService userService;

    @Value("${temp.location}")
    private String tempLocation;

    @Value("${undersecretary.key.password}")
    private String password;

    @Override
    public Map<String, Object> encryptFile(FileEncryptionDto dto, String token) {
        Long start = System.nanoTime();

        Map<String, Object> encryptionResult = new HashMap<>();
        byte[] fileBytes = dto.getFileBytes();
        String userId = dto.getUserId();
        Long fileId = dto.getFileId();
        String approach = dto.getEncryptionType();

        try{
            SecretKey secretKey = CryptoUtils.generateAESKey();
            byte[] iv = CryptoUtils.generateIV();

            byte[] encryptedFileBytes = CryptoUtils.encryptFileByAES(fileBytes, secretKey, iv);
            String encryptedAESKeyBase64 = null;
            if(approach.equals("HYBRID")){
                encryptedAESKeyBase64 = encryptAESByUserKey(userId, secretKey, token);
            } else if(approach.equals("SYMMETRIC")){
                encryptedAESKeyBase64 = Base64.getEncoder().encodeToString(secretKey.getEncoded());
            }
            Long end = System.nanoTime();
            Long encryptionTime = (end - start) / 1000000;
            log.info("EncryptFile -> Encryption Time In ms: {}, encrypted file size is {} MB, original file size is {} MB",
                    encryptionTime,
                    encryptedFileBytes.length / (1024.0 * 1024.0),
                    fileBytes.length / (1024.0 * 1024.0)
            );
            log.info("EncryptFile -> File Size Increase %: {}",
                    (encryptedFileBytes.length - fileBytes.length) * 100 / fileBytes.length);

            String encryptedIV = Base64.getEncoder().encodeToString(iv);

            FileSecurityKey keyDto = FileSecurityKey.builder()
                    .file(Math.toIntExact(fileId)).wrappedKey(encryptedAESKeyBase64)
                    .iv(encryptedIV).encryptionType(approach).userId(userId)
                    .createdAt(LocalDateTime.now())
                    .build();
            writeEncryptedFile(dto.getLocation(), encryptedFileBytes);
            saveFileSecurityKeyData(keyDto);

            encryptionResult.put("status", HttpStatus.OK);
            encryptionResult.put("encryptionTime", encryptionTime);
            encryptionResult.put("message", "Encrypted file successfully");
        } catch (IOException ex) {
            encryptionResult.put("status", HttpStatus.INTERNAL_SERVER_ERROR);
            encryptionResult.put("message", ex.getMessage());
            throw new RuntimeException("Error when write the encrypted file.",ex);
        }
        catch (Exception e) {
            encryptionResult.put("status", HttpStatus.INTERNAL_SERVER_ERROR);
            encryptionResult.put("message", e.getMessage());
            throw new RuntimeException("Error when encrypt the file.",e);
        }

        return encryptionResult;
    }

    public String encryptAESByUserKey(String userId, SecretKey secretAESKey, String token) throws Exception {
        Map<String, Object> userKeyResult = userService.getUserKey(userId, token);

        UserKey userKeyData = userService.userKeyMapper(userKeyResult);

        String publicKeyBase64 = userKeyData.getPublicKey();
        PublicKey publicKey = RSAKeyUtils.convertBase64ToPublicKey(publicKeyBase64);
        return CryptoUtils.encryptAESKeyWithRSA(secretAESKey, publicKey);
    }

    public FileSecurityKey saveFileSecurityKeyData(FileSecurityKey dto) {
        return securityKeyRepository.save(dto);
    }


    /**
     * Store the encrypted file in the same location of original file
     */
    private boolean writeEncryptedFile(String filepath, byte[] encryptedFileBytes) {
        filepath = filepath + ".enc";
        try(FileOutputStream fos = new FileOutputStream(filepath)){
            fos.write(encryptedFileBytes);
            fos.flush();
            log.info("File encrypted and save successfully at {}.", filepath);
            return true;
        }catch (IOException e) {
            log.error("Write failed: {}", filepath, e);
            return false;
        }
    }
}
