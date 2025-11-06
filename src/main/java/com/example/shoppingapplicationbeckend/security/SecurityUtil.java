package com.example.shoppingapplicationbeckend.security;

import com.example.shoppingapplicationbeckend.security.jwt.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

public final class SecurityUtil {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";

    private SecurityUtil() {
    }

    private static Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }

    public static Long getCurrentUserId() {
        Authentication authentication = getAuthentication();
        if (!isAuthenticated(authentication)) {
            return null;
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof UserPrincipal) {
            return ((UserPrincipal) principal).getId();
        }
        return null;
    }

    public static boolean isAdmin() {
        return hasRole(ROLE_ADMIN);
    }

    private static boolean hasRole(String role) {
        Authentication authentication = getAuthentication();
        if (!isAuthenticated(authentication) || authentication.getAuthorities() == null) {
            return false;
        }

        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if (role.equals(authority.getAuthority())) {
                return true;
            }
        }
        return false;
    }

    private static boolean isAuthenticated(Authentication authentication) {
        return authentication != null && authentication.isAuthenticated();
    }
}
