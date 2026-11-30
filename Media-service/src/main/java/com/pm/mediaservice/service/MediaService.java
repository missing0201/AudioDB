package com.pm.mediaservice.service;

import com.pm.mediaservice.dto.MediaResponse;
import com.pm.mediaservice.exception.*;
import com.pm.mediaservice.model.*;
import com.pm.mediaservice.repository.MediaAssetRepository;
import com.pm.mediaservice.repository.MediaGrantRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class MediaService {
    private static final Logger log = LoggerFactory.getLogger(MediaService.class);
    private static final List<String> VARIANTS = List.of("original", "medium", "thumb");

    public record MediaFile(byte[] bytes, String contentType, boolean publicCache) {}

    private final MediaAssetRepository assets;
    private final MediaGrantRepository grants;
    private final StorageService storage;
    private final ImageProcessor images;

    public MediaService(MediaAssetRepository assets, MediaGrantRepository grants,
                        StorageService storage, ImageProcessor images) {
        this.assets = assets;
        this.grants = grants;
        this.storage = storage;
        this.images = images;
    }

    @Transactional
    public MediaResponse upload(MultipartFile file, AssetPurpose purpose, String userId, boolean admin) {
        if (purpose.isAdminOnly() && !admin) {
            throw new MediaAccessDeniedException("You cannot upload " + purpose + " files");
        }
        if (file.isEmpty()) throw new InvalidMediaException("File is empty");
        if (file.getSize() > purpose.getMaxBytes()) {
            throw new InvalidMediaException(
                    "File is larger than " + purpose.getMaxBytes() / (1024 * 1024) + " MB");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new InvalidMediaException("Could not read upload");
        }
        ImageProcessor.Processed processed = images.process(bytes);

        UUID id = UUID.randomUUID();
        MediaAsset asset = new MediaAsset();
        asset.setId(id);
        asset.setOwnerId(userId);
        asset.setPurpose(purpose);
        asset.setVisibility(purpose.getVisibility());
        asset.setStatus(AssetStatus.PENDING);
        asset.setContentType("image/jpeg");
        asset.setSizeBytes(processed.original().length);
        asset.setStorageKey(id.toString());
        assets.save(asset);

        // Files are written after the row is saved: if storing fails, the transaction rolls back.
        storage.store(key(asset, "original"), processed.original());
        storage.store(key(asset, "medium"), processed.medium());
        storage.store(key(asset, "thumb"), processed.thumb());
        return MediaResponse.from(asset);
    }

    @Transactional(readOnly = true)
    public MediaFile read(UUID id, String size, String userId, boolean admin) {
        MediaAsset asset = find(id);
        if (!canView(asset, userId, admin)) {
            throw new MediaNotFoundException("Media not found");   // 404, so existence is not leaked
        }
        String variant = (size == null || size.isBlank()) ? "medium" : size;
        if (!VARIANTS.contains(variant)) {
            throw new InvalidMediaException("size must be thumb, medium or original");
        }
        boolean publicCache = asset.getVisibility() == Visibility.PUBLIC
                && asset.getStatus() == AssetStatus.READY;
        return new MediaFile(storage.load(key(asset, variant)), asset.getContentType(), publicCache);
    }

    @Transactional
    public MediaResponse confirm(UUID id, String userId) {
        MediaAsset asset = find(id);
        isOwner(asset, userId);
        asset.setStatus(AssetStatus.READY);
        return MediaResponse.from(asset);
    }

    @Transactional
    public void grant(UUID id, String ownerId, String targetUserId) {
        MediaAsset asset = find(id);
        isOwner(asset, ownerId);
        if (asset.getVisibility() == Visibility.PUBLIC) return;   // nothing to grant
        if (!grants.existsByAssetIdAndUserId(id, targetUserId)) {
            grants.save(new MediaGrant(id, targetUserId));
        }
    }

    @Transactional
    public void delete(UUID id, String userId, boolean admin) {
        MediaAsset asset = find(id);
        if (!admin) isOwner(asset, userId);
        removeFiles(asset);
        assets.delete(asset);
    }

    /** Removes uploads that no service confirmed within 24 hours. */
    @Scheduled(initialDelay = 60_000L, fixedDelay = 3_600_000L)
    @Transactional
    public void cleanupPending() {
        Instant cutoff = Instant.now().minus(Duration.ofHours(24));
        List<MediaAsset> stale = assets.findByStatusAndCreatedAtBefore(AssetStatus.PENDING, cutoff);
        for (MediaAsset asset : stale) {
            removeFiles(asset);
            assets.delete(asset);
        }
        if (!stale.isEmpty()) log.info("Removed {} unconfirmed uploads", stale.size());
    }

    // ---- helpers ----

    private MediaAsset find(UUID id) {
        return assets.findById(id).orElseThrow(() -> new MediaNotFoundException("Media not found"));
    }

    private void isOwner(MediaAsset asset, String userId) {
        if (!asset.getOwnerId().equals(userId)) {
            throw new MediaAccessDeniedException("Only the owner can do this");
        }
    }

    private boolean canView(MediaAsset asset, String userId, boolean admin) {
        if (asset.getStatus() == AssetStatus.READY && asset.getVisibility() == Visibility.PUBLIC) return true;
        if (userId == null) return false;
        if (admin || asset.getOwnerId().equals(userId)) return true;
        return asset.getStatus() == AssetStatus.READY
                && grants.existsByAssetIdAndUserId(asset.getId(), userId);
    }

    private String key(MediaAsset asset, String variant) {
        return asset.getStorageKey() + "/" + variant + ".jpg";
    }

    private void removeFiles(MediaAsset asset) {
        for (String variant : VARIANTS) {
            try {
                storage.delete(key(asset, variant));
            } catch (StorageException e) {
                log.warn("Could not delete {} of {}", variant, asset.getId(), e);
            }
        }
    }
}