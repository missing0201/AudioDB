package com.pm.personalaudioservice.request;

import com.pm.audiodbsecurity.CurrentUser;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Users ask for a missing model to be added or an existing one fixed; catalogue admins
 * approve or reject. Approving records the decision; the admin then makes the edit in the editor.
 */
@RestController
@RequestMapping("/catalog-requests")
@Tag(name = "Catalogue requests", description = "Suggest new models or fixes; reviewed by admins")
public class CatalogRequestController {

    private final CatalogRequestService service;

    public CatalogRequestController(CatalogRequestService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<CatalogRequestDTOs.Response> create(@Valid @RequestBody CatalogRequestDTOs.Create body,
                                                              @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(body, CurrentUser.id(jwt)));
    }

    @GetMapping("/mine")
    @PreAuthorize("isAuthenticated()")
    public List<CatalogRequestDTOs.Response> mine(@AuthenticationPrincipal Jwt jwt) {
        return service.mine(CurrentUser.id(jwt));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('admin:personal-audio')")
    public List<CatalogRequestDTOs.Response> list(@RequestParam(required = false) CatalogRequest.Status status) {
        return service.list(status);
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasAuthority('admin:personal-audio')")
    public CatalogRequestDTOs.Response approve(@PathVariable Long id, @Valid @RequestBody(required = false) CatalogRequestDTOs.Review body,
                                               @AuthenticationPrincipal Jwt jwt) {
        return service.review(id, true, body == null ? null : body.note(), CurrentUser.id(jwt));
    }

    @PostMapping("/{id}/reject")
    @PreAuthorize("hasAuthority('admin:personal-audio')")
    public CatalogRequestDTOs.Response reject(@PathVariable Long id, @Valid @RequestBody(required = false) CatalogRequestDTOs.Review body,
                                              @AuthenticationPrincipal Jwt jwt) {
        return service.review(id, false, body == null ? null : body.note(), CurrentUser.id(jwt));
    }

    @ExceptionHandler(CatalogRequestException.class)
    public ResponseEntity<Map<String, String>> handle(CatalogRequestException e) {
        return ResponseEntity.status(e.getStatus()).body(Map.of("message", e.getMessage()));
    }
}
