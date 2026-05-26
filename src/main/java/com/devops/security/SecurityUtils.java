package com.devops.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
public class SecurityUtils {

    private SecurityUtils() {}

    public static JwtPrincipal getCurrentUser() {
        Authentication auth = org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof JwtPrincipal) {
            return (JwtPrincipal) auth.getPrincipal();
        }
        return null;
    }

    public static UUID getCurrentUserId() {
        JwtPrincipal principal = getCurrentUser();
        return principal != null ? principal.getUserId() : null;
    }

    public static String getCurrentUserRole() {
        JwtPrincipal principal = getCurrentUser();
        return principal != null ? principal.getRole() : null;
    }

    public static String getCurrentUsername() {
        JwtPrincipal principal = getCurrentUser();
        return principal != null ? principal.getUsername() : null;
    }
}
