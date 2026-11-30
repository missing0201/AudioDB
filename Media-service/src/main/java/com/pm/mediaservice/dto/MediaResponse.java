package com.pm.mediaservice.dto;

import com.pm.mediaservice.model.*;

import java.util.UUID;

public record MediaResponse(
        UUID id,
        AssetPurpose purpose,
        Visibility visibility,
        AssetStatus status,
        String contentType,
        long sizeBytes,
        String url) {

    public static MediaResponse from(MediaAsset a) {
        return new MediaResponse(a.getId(), a.getPurpose(), a.getVisibility(), a.getStatus(),
                a.getContentType(), a.getSizeBytes(), "/api/media/" + a.getId());
    }
}
