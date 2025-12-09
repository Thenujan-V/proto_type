package com.prototype.userservice.service.serviceImpl;

import com.prototype.commonService.dto.UserKeyData;
import com.prototype.commonService.model.keyManagement.UserKey;
import com.prototype.commonService.utils.RSAKeyUtils;
import com.prototype.userservice.repository.UserKeyManagerRepository;
import com.prototype.userservice.service.UserKeyManagerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserKeyManagerServiceImpl implements UserKeyManagerService {
    private final UserKeyManagerRepository keyManagerRepository;
    private static final String KEY_STORE_BASE_PATH = "C:/proto/userkeystore";

    @Value("${undersecretary.key.password}")
    private String password;

    @Override
    public UserKey generateAndStoreKey(String username) {
        Optional<UserKey> exisitingKey = keyManagerRepository.findByUserId(username);
        if(exisitingKey.isPresent()){
            return exisitingKey.get();
        }
        try{
            Path path = Paths.get(KEY_STORE_BASE_PATH);
            if(!Files.exists(path)){
                Files.createDirectories(path);
            }
            String keystoreFile = path.resolve(username + ".p12").toString();
            UserKeyData userKeyGeneration = RSAKeyUtils.generateUserKeys(username, keystoreFile, password);

            UserKey userKey = UserKey.builder().userId(username).publicKey(userKeyGeneration.getPublicKeyBase64())
                    .alias(username).fileName(userKeyGeneration.getKeyStoreFile()).keyType("RSA")
                    .createdAt(LocalDateTime.now()).build();
            return keyManagerRepository.save(userKey);
        }catch (Exception e){
            log.error("Failed to generate key for user {}", username, e);
            throw new RuntimeException("Key generation failed for " + username, e);
        }
    }

    @Override
    public UserKey fetchData(String username) {
        Optional<UserKey> userKeyData = keyManagerRepository.findByUserId(username);
        if(userKeyData.isPresent()){
            return userKeyData.get();
        }
        else {
           return generateAndStoreKey(username);
        }
    }
}
