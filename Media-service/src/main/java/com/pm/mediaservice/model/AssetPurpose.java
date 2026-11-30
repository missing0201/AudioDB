package com.pm.mediaservice.model;

import lombok.Getter;

/** One place that decides the rules for each kind of upload. */
@Getter
public enum AssetPurpose {
    //            visibility          max bytes   admin only
    AVATAR        (Visibility.PUBLIC,  2_097_152L, false),
    LISTING_PHOTO (Visibility.PUBLIC, 10_485_760L, false),
    POSTAGE_PROOF (Visibility.PRIVATE,10_485_760L, false),
    CATALOG_IMAGE (Visibility.PUBLIC, 10_485_760L, true);

    private final Visibility visibility;
    private final long maxBytes;
    private final boolean adminOnly;

    AssetPurpose(Visibility visibility, long maxBytes, boolean adminOnly) {
        this.visibility = visibility;
        this.maxBytes = maxBytes;
        this.adminOnly = adminOnly;
    }
}
