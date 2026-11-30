package com.pm.usedmarketservice.dto.response;

import java.math.BigDecimal;

/** average is null when the user has no ratings yet. */
public record UserRatingsResponse(String userId, BigDecimal average, long count,
                                  PageResponse<RatingResponse> ratings) {}