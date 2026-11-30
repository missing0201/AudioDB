package com.pm.mediaservice.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Table(name = "media_grant")
@IdClass(MediaGrantId.class)
@Getter
@Setter
@NoArgsConstructor
public class MediaGrant {

    @Id
    @Column(name = "asset_id")
    private UUID assetId;

    @Id
    @Column(name = "user_id")
    private String userId;

    public MediaGrant(UUID assetId, String userId) {
        this.assetId = assetId;
        this.userId = userId;
    }
}
