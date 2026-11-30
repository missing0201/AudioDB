package com.pm.usedmarketservice.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateRatingRequest(
        @NotNull Long tradeId,
        @NotNull @Min(1) @Max(5) Integer stars,
        @Size(max = 300) String comment) {}