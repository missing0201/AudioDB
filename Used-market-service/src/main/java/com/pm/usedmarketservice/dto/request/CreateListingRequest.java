package com.pm.usedmarketservice.dto.request;

import com.pm.usedmarketservice.model.ItemCondition;
import com.pm.usedmarketservice.model.ProductType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record CreateListingRequest(
        @NotNull ProductType productType,
        @NotNull @Positive Long productId,
        @Size(max = 2000) String description,
        @NotNull ItemCondition condition,
        @NotNull @Positive BigDecimal price,
        @NotBlank @Size(min = 3, max = 3) String currency,
        @Pattern(regexp = "^[A-Za-z]{2}$", message = "country must be a 2-letter code") String country,
        @NotBlank @Size(max = 100) String city,
        @Size(max = 5) List<UUID> photoAssetIds) {}