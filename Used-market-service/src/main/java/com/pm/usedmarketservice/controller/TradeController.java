package com.pm.usedmarketservice.controller;

import com.pm.audiodbsecurity.CurrentUser;
import com.pm.usedmarketservice.dto.request.RequestTradeRequest;
import com.pm.usedmarketservice.dto.request.ShipRequest;
import com.pm.usedmarketservice.dto.response.TradeResponse;
import com.pm.usedmarketservice.security.Roles;
import com.pm.usedmarketservice.service.TradeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/trades")
@PreAuthorize("isAuthenticated()")
public class TradeController {

    private final TradeService service;

    public TradeController(TradeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TradeResponse> request(@Valid @RequestBody RequestTradeRequest body,
                                                 @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(service.request(body.listingId(), CurrentUser.id(jwt)));
    }

    @GetMapping("/mine")
    public List<TradeResponse> mine(@AuthenticationPrincipal Jwt jwt) {
        return service.mine(CurrentUser.id(jwt));
    }

    @GetMapping("/{id}")
    public TradeResponse get(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt, Authentication auth) {
        return service.get(id, CurrentUser.id(jwt), Roles.isAdmin(auth));
    }

    @PostMapping("/{id}/accept")
    public TradeResponse accept(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.accept(id, CurrentUser.id(jwt));
    }

    @PostMapping("/{id}/decline")
    public TradeResponse decline(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.decline(id, CurrentUser.id(jwt));
    }

    @PostMapping("/{id}/cancel")
    public TradeResponse cancel(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.cancel(id, CurrentUser.id(jwt));
    }

    @PostMapping("/{id}/ship")
    public TradeResponse ship(@PathVariable Long id, @Valid @RequestBody ShipRequest body,
                              @AuthenticationPrincipal Jwt jwt) {
        return service.ship(id, body, CurrentUser.id(jwt), jwt.getTokenValue());
    }

    @PostMapping("/{id}/confirm")
    public TradeResponse confirm(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
        return service.confirm(id, CurrentUser.id(jwt));
    }
}