package com.revconnect.messageservice.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class AuthUtil {

    public static Long getLoggedInUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof Long) {
            return (Long) authentication.getPrincipal(); // The JWT filter sets the principal as Long (userId)
        }
        throw new RuntimeException("Unauthorized: User is not logged in");
    }

    public static String getLoggedInUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getCredentials() instanceof String) {
            return (String) authentication.getCredentials(); // The JWT filter sets the credentials as String (username)
        }
        return null; // Or throw depending on if it's strictly needed
    }
}
