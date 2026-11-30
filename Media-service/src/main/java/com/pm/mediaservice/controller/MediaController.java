package com.pm.mediaservice.controller;

import com.pm.audiodbsecurity.CurrentUser;
import com.pm.mediaservice.dto.GrantRequest;
import com.pm.mediaservice.dto.MediaResponse;
import com.pm.mediaservice.model.AssetPurpose;
import com.pm.mediaservice.service.MediaService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.util.UUID;

@RestController
@RequestMapping("/media")
public class MediaController {

    private static final String ADMIN_AUTHORITY = "admin:media";

    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<MediaResponse> upload(@RequestParam("file") MultipartFile file,
                                                @RequestParam("purpose") AssetPurpose purpose,
                                                @AuthenticationPrincipal Jwt jwt,
                                                Authentication auth) {
        MediaResponse created = mediaService.upload(file, purpose, CurrentUser.id(jwt), isAdmin(auth));
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /** Public for public assets; for private ones the service checks owner, grant or admin. */
    @GetMapping("/{id}")
    public ResponseEntity<byte[]> get(@PathVariable UUID id,
                                      @RequestParam(required = false) String size,
                                      @AuthenticationPrincipal Jwt jwt,
                                      Authentication auth) {
        String userId = jwt == null ? null : CurrentUser.id(jwt);
        MediaService.MediaFile file = mediaService.read(id, size, userId, isAdmin(auth));
        CacheControl cache = file.publicCache()
                ? CacheControl.maxAge(Duration.ofDays(7)).cachePublic()
                : CacheControl.noStore();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(file.contentType()))
                .cacheControl(cache)
                .body(file.bytes());
    }

    @PostMapping("/{id}/confirm")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<MediaResponse> confirm(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(mediaService.confirm(id, CurrentUser.id(jwt)));
    }

    @PostMapping("/{id}/grants")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> grant(@PathVariable UUID id,
                                      @Valid @RequestBody GrantRequest request,
                                      @AuthenticationPrincipal Jwt jwt) {
        mediaService.grant(id, CurrentUser.id(jwt), request.userId());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> delete(@PathVariable UUID id,
                                       @AuthenticationPrincipal Jwt jwt,
                                       Authentication auth) {
        mediaService.delete(id, CurrentUser.id(jwt), isAdmin(auth));
        return ResponseEntity.noContent().build();
    }

    private static boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> ADMIN_AUTHORITY.equals(a.getAuthority()));
    }
}