package com.pm.userservice.controller;

import com.pm.audiodbsecurity.CurrentUser;
import com.pm.userservice.dto.ProfileResponse;
import com.pm.userservice.dto.UpdateProfileRequest;
import com.pm.userservice.service.UserProfileService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserProfileService service;

    public UserController(UserProfileService service) {
        this.service = service;
    }

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ProfileResponse me(@AuthenticationPrincipal Jwt jwt) {
        return ProfileResponse.from(service.getOrCreate(CurrentUser.id(jwt)));
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ProfileResponse updateMe(@AuthenticationPrincipal Jwt jwt,
                                    @Valid @RequestBody UpdateProfileRequest request) {
        return ProfileResponse.from(service.update(CurrentUser.id(jwt), request));
    }

    @GetMapping("/{userId}")
    public ProfileResponse byId(@PathVariable String userId) {
        return ProfileResponse.from(service.getByAuth0Id(userId));
    }
}