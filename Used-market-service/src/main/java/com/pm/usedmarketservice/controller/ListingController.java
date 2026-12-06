package com.pm.usedmarketservice.controller;

import com.pm.audiodbsecurity.CurrentUser;
import com.pm.usedmarketservice.dto.request.CreateListingRequest;
import com.pm.usedmarketservice.dto.request.PatchListingRequest;
import com.pm.usedmarketservice.dto.response.ListingResponse;
import com.pm.usedmarketservice.dto.response.PageResponse;
import com.pm.usedmarketservice.model.*;
import com.pm.usedmarketservice.security.Roles;
import com.pm.usedmarketservice.service.ListingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/listings")
public class ListingController {

    private final ListingService service;

    public ListingController(ListingService service) {
        this.service = service;
    }

    @GetMapping   // public (see audiodb.security.public-get-paths)
    public PageResponse<ListingResponse> search(
            @RequestParam(required = false) ProductType productType,
            @RequestParam(required = false) Long productId,
            @RequestParam(required = false) ItemCondition condition,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String currency,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) ListingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "newest") String sort) {
        return service.search(productType, productId, condition, country, currency,
                minPrice, maxPrice, status, page, size, sort);
    }

    @GetMapping("/{id}")   // public
    public ListingResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ListingResponse> create(@Valid @RequestBody CreateListingRequest request,
                                                  @AuthenticationPrincipal Jwt jwt) {
        ListingResponse created = service.create(request, CurrentUser.id(jwt), jwt.getTokenValue());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PatchMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ListingResponse update(@PathVariable Long id,
                                  @Valid @RequestBody PatchListingRequest request,
                                  @AuthenticationPrincipal Jwt jwt, Authentication auth) {
        return service.update(id, request, CurrentUser.id(jwt), Roles.isAdmin(auth), jwt.getTokenValue());
    }

    @DeleteMapping("/{id}")   // cancels; the row is kept for trade history
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> cancel(@PathVariable Long id,
                                       @AuthenticationPrincipal Jwt jwt, Authentication auth) {
        service.cancel(id, CurrentUser.id(jwt), Roles.isAdmin(auth));
        return ResponseEntity.noContent().build();
    }
}