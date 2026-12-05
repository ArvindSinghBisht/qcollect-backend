package com.example.qcollect.common.security;

import com.example.qcollect.auth.security.CustomUserDetails;
import com.example.qcollect.common.exception.BadRequestException;
import org.springframework.security.core.Authentication;

import java.util.UUID;

/**
 * Resolves the authenticated user id from Spring Security.
 * JWT subject is the email, so {@code authentication.getName()} must not be parsed as a UUID.
 */
public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static UUID requireUserId(Authentication authentication) {
        return requireUserDetails(authentication).getUserId();
    }

    public static CustomUserDetails requireUserDetails(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            throw new BadRequestException("Unauthenticated request.");
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof CustomUserDetails details) {
            return details;
        }

        throw new BadRequestException("Invalid authentication principal.");
    }
}
