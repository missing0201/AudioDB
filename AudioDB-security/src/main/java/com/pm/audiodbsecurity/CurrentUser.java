package com.pm.audiodbsecurity;

import org.springframework.security.oauth2.jwt.Jwt;

public final class CurrentUser {
    private CurrentUser() {}

    /** Auth0 user id, e.g. "auth0|64f1..." or "google-oauth2|1177..." */
    public static String id(Jwt jwt) {
        return jwt.getSubject();
    }
}
