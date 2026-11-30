package com.pm.usedmarketservice.security;

import org.springframework.security.core.Authentication;

/** Admin means the Auth0 permission "admin:market" (the token's permissions become authorities). */
public final class Roles {
    public static final String ADMIN = "admin:market";
    private Roles() {}

    public static boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> ADMIN.equals(a.getAuthority()));
    }
}