package com.aoop.project.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Component
public class CurrentUser {
    private JwtAuthenticationToken authentication() {
        if (SecurityContextHolder.getContext().getAuthentication() instanceof JwtAuthenticationToken jwt
                && jwt.isAuthenticated()) {
            return jwt;
        }
        throw new ResponseStatusException(UNAUTHORIZED);
    }

    public String id() {
        return authentication().getToken().getSubject();
    }

    public String role() {
        return authentication().getToken().getClaimAsString("role");
    }

    public void requireOwner(String ownerId) {
        requireMatch(id(), ownerId);
    }

    public static void requireMatch(String expected, String supplied) {
        if (!expected.equals(supplied)) {
            throw new ResponseStatusException(FORBIDDEN, "Access denied");
        }
    }
}
