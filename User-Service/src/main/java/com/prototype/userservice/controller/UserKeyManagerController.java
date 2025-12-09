package com.prototype.userservice.controller;

import com.prototype.commonService.model.keyManagement.UserKey;
import com.prototype.userservice.service.UserKeyManagerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@Controller
@RequestMapping("/user-key")
@RequiredArgsConstructor
public class UserKeyManagerController {
    private final UserKeyManagerService keyManagerService;

    @PostMapping(value = "/")
    public ResponseEntity<UserKey> generateKeyForUser(@RequestParam(name = "username") String username) {
        UserKey generatedKey  = keyManagerService.generateAndStoreKey(username);
        if(generatedKey == null){
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(generatedKey);
    }

    @GetMapping(value = "/key")
    public ResponseEntity<UserKey> getUserKey(@RequestParam(name = "username") String username) {
        UserKey userKeyData  = keyManagerService.fetchData(username);
        return (userKeyData == null)
                ? ResponseEntity.notFound().build()
                : ResponseEntity.ok(userKeyData);
    }
}
