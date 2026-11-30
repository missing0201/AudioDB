package com.pm.mediaservice.repository;

import com.pm.mediaservice.model.AssetStatus;
import com.pm.mediaservice.model.MediaAsset;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface MediaAssetRepository extends JpaRepository<MediaAsset, UUID> {
    List<MediaAsset> findByStatusAndCreatedAtBefore(AssetStatus status, Instant cutoff);
}