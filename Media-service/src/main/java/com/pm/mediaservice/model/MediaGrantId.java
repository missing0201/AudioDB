package com.pm.mediaservice.model;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class MediaGrantId implements Serializable {
    private UUID assetId;
    private String userId;

    public MediaGrantId() {}

    public MediaGrantId(UUID assetId, String userId) {
        this.assetId = assetId;
        this.userId = userId;
    }

    @Override public boolean equals(Object o) {
        return o instanceof MediaGrantId g
                && Objects.equals(assetId, g.assetId) && Objects.equals(userId, g.userId);
    }
    @Override public int hashCode() { return Objects.hash(assetId, userId); }
}