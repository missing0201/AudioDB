package com.pm.usedmarketservice.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public record ShipRequest(
        @NotBlank @Size(max = 64) String carrier,
        @NotBlank @Pattern(regexp = "^[A-Za-z0-9][A-Za-z0-9 \\-]{3,63}$",
                message = "tracking number must be 4-64 letters, digits, spaces or dashes") String trackingNumber,
        @NotNull UUID proofAssetId) {}