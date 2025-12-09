package com.prototype.apiservice.utils;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

public class TokenUtil {

    private TokenUtil() {
    }

    private static final Jwt JWT = (Jwt) SecurityContextHolder.getContext().getAuthentication().getPrincipal();

    public static String getUsernameFromToken() {
        return JWT.getClaimAsString("preferred_username");
    }

    public static String getSessionIdFromToken() {
        return JWT.getClaimAsString("sid");
    }
}
