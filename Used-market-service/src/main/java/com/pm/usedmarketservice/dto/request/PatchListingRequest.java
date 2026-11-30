package com.pm.usedmarketservice.dto.request;

import com.pm.usedmarketservice.model.ItemCondition;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** Every field is optional; only the ones sent are changed. Product cannot be changed. */
public record PatchListingRequest(
        @Size(max = 2000) String description,
        ItemCondition condition,
        @Positive BigDecimal price,
        @Size(min = 3, max = 3) String currency,
        @Pattern(regexp = "^[A-Za-z]{2}$", message = "country must be a 2-letter code") String country,
        @Size(max = 100) String city) {}