package com.prototype.cryptoservice.service.serviceImpl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prototype.commonService.dto.FileDecryptionDto;
import com.prototype.commonService.model.keyManagement.FileSecurityKey;
import com.prototype.commonService.model.keyManagement.UserKey;
import com.prototype.commonService.utils.CryptoUtils;
import com.prototype.commonService.utils.RSAKeyUtils;
import com.prototype.cryptoservice.repository.FileSecurityKeyRepository;
import com.prototype.cryptoservice.service.DecryptionService;
import com.prototype.cryptoservice.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.PrivateKey;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class DecryptionServiceImpl implements DecryptionService {
    private final FileSecurityKeyRepository fileSecurityKeyRepository;
    private final UserService userService;

    @Value("${temp.location}")
    private String tempLocation;

    @Value("${undersecretary.key.password}")
    private String password;

    public FileSecurityKey getFileSecurityKeyData(Integer fileId) {
        return fileSecurityKeyRepository.findByFile(fileId);
    }

    @Override
    public Map<String, Object> getDecryptedFileByte(FileDecryptionDto dto, String token) throws Exception {
        Long start = System.nanoTime();

        String encryptedLocation = dto.getLocation() + ".enc";
        File file = new File(encryptedLocation);
        byte[] encryptedFileBytes = Files.readAllBytes(file.toPath());
        FileSecurityKey fileKeyData = getFileSecurityKeyData(dto.getFileId());

        byte[] decodedIV = Base64.getDecoder().decode(fileKeyData.getIv());
        String wrappedAesKey = fileKeyData.getWrappedKey();

        SecretKey decryptedAES = null;

        if(fileKeyData.getEncryptionType().equals("HYBRID")){
            Map<String, Object> userDataResult = userService.getUserKey(dto.getUsername(), token);

            UserKey userKeyData = userService.userKeyMapper(userDataResult);

            PrivateKey privateKey = RSAKeyUtils.loadPrivateKey(userKeyData.getAlias(), userKeyData.getFileName(), password);
            decryptedAES = CryptoUtils.decryptAESKeyWithRSA(wrappedAesKey, privateKey);

        } else if (fileKeyData.getEncryptionType().equals("SYMMETRIC")) {
            byte[] base64AesKey = Base64.getDecoder().decode(wrappedAesKey);
            decryptedAES = new SecretKeySpec(base64AesKey, "AES");
        } else {
            throw new Exception("Invalid encryption type");
        }
        byte[] decryptedFileBytes = CryptoUtils.decryptFileByAES(encryptedFileBytes, decryptedAES, decodedIV);
        Long end = System.nanoTime();
        Long decryptionTime = (end - start) / 1000000;
        log.info("UploadFile -> Decryption Time In ms {}, file size is {}", decryptionTime, decryptedFileBytes.length);

        Long fileSize = Math.round(decryptedFileBytes.length / 1024.0 * 1024.0);

        Path path = downloadFileAsTemp(decryptedFileBytes, dto.getFilename());
        Map<String, Object> decryptedData = new HashMap<>();
        decryptedData.put("status", HttpStatus.OK.value());
        decryptedData.put("message", "file successfully decrypted");
        decryptedData.put("decryptionTime", decryptionTime);
        decryptedData.put("encryptionType", fileKeyData.getEncryptionType());
        decryptedData.put("fileSize", fileSize);
        return decryptedData;

    }

    public Path downloadFileAsTemp(byte[] decryptedFileByte, String filename) throws Exception {
        return Files.write(Path.of("C:/proto/temp/" + filename), decryptedFileByte);
    }

}
