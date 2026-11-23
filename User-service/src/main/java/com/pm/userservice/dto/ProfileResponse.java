package com.pm.userservice.dto;

import com.pm.userservice.model.UserProfile;
import java.time.Instant;

public record ProfileResponse(String userId, String displayName, String bio, String avatarUrl,
                              String country, boolean sellerVerified, Instant memberSince) {

    public static ProfileResponse from(UserProfile p) {
        return new ProfileResponse(p.getAuth0Id(), p.getUserName(), p.getBio(), p.getAvatarUrl(),
                p.getCountry(), p.isSellerVerified(), p.getCreatedAt());
    }
}