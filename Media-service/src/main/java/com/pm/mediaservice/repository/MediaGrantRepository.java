package com.pm.mediaservice.repository;

import com.pm.mediaservice.model.MediaGrant;
import com.pm.mediaservice.model.MediaGrantId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MediaGrantRepository extends JpaRepository<MediaGrant, MediaGrantId> {
    boolean existsByAssetIdAndUserId(UUID assetId, String userId);
}