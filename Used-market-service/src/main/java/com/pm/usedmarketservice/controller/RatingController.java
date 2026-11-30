package com.pm.usedmarketservice.controller;

import com.pm.audiodbsecurity.CurrentUser;
import com.pm.usedmarketservice.dto.request.CreateRatingRequest;
import com.pm.usedmarketservice.dto.response.RatingResponse;
import com.pm.usedmarketservice.dto.response.UserRatingsResponse;
import com.pm.usedmarketservice.service.RatingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ratings")
public class RatingController {

    private final RatingService service;

    public RatingController(RatingService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<RatingResponse> create(@Valid @RequestBody CreateRatingRequest request,
                                                 @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request, CurrentUser.id(jwt)));
    }

    @GetMapping("/user/{userId}")   // public (see audiodb.security.public-get-paths)
    public UserRatingsResponse forUser(@PathVariable String userId,
                                       @RequestParam(defaultValue = "0") int page,
                                       @RequestParam(defaultValue = "20") int size) {
        return service.forUser(userId, page, size);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('admin:market')")
    public ResponseEntity<Void> adminDelete(@PathVariable Long id) {
        service.adminDelete(id);
        return ResponseEntity.noContent().build();
    }
}