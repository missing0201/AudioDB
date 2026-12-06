package com.pm.personalaudioservice.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.Instant;

/** Request and response shapes for /catalog-requests. */
public final class CatalogRequestDTOs {
    private CatalogRequestDTOs() {}

    /** ADD needs brand + model; CHANGE needs productId. details always explains what and why. */
    public record Create(
            @NotNull CatalogRequest.Kind kind,
            @NotNull CatalogRequest.Type requestType,
            @Positive Long productId,
            @Size(max = 60) String brand,
            @Size(max = 60) String model,
            @PositiveOrZero BigDecimal msrp,
            @NotBlank @Size(max = 2000) String details) {}

    public record Review(@Size(max = 1000) String note) {}

    public record Response(
            Long id, CatalogRequest.Kind kind, CatalogRequest.Type requestType, Long productId,
            String brand, String model, BigDecimal msrp, String details,
            String requesterId, CatalogRequest.Status status, String adminNote,
            Instant createdAt, Instant reviewedAt) {

        static Response from(CatalogRequest r) {
            return new Response(r.getId(), r.getKind(), r.getRequestType(), r.getProductId(),
                    r.getBrand(), r.getModel(), r.getMsrp(), r.getDetails(),
                    r.getRequesterId(), r.getStatus(), r.getAdminNote(),
                    r.getCreatedAt(), r.getReviewedAt());
        }
    }
}
