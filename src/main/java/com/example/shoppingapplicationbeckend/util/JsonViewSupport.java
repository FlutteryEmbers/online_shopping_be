package com.example.shoppingapplicationbeckend.util;

import com.example.shoppingapplicationbeckend.dto.Views;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.json.MappingJacksonValue;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Centralized helper for applying role-based Jackson views to responses.
 */
@Component
public class JsonViewSupport {

    public ResponseEntity<?> respond(HttpStatus status, Object body) {
        return ResponseEntity.status(status).body(applyView(body));
    }

    public ResponseEntity<?> respondOk(Object body) {
        return respond(HttpStatus.OK, body);
    }

    public MappingJacksonValue applyView(Object body) {
        MappingJacksonValue wrapper = new MappingJacksonValue(body);
        wrapper.setSerializationView(resolveView());
        return wrapper;
    }

    private Class<?> resolveView() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getAuthorities() == null) {
            return Views.Public.class;
        }

        boolean hasUserRole = false;
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            String role = authority.getAuthority();
            if ("ROLE_ADMIN".equals(role)) {
                return Views.Admin.class;
            }
            if ("ROLE_USER".equals(role)) {
                hasUserRole = true;
            }
        }

        return hasUserRole ? Views.User.class : Views.Public.class;
    }
}
