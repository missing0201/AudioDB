package com.pm.usedmarketservice.dto.request;

import jakarta.validation.constraints.NotNull;

public record RequestTradeRequest(@NotNull Long listingId) {}