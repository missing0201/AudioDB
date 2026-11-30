package com.pm.usedmarketservice.dto.response;

import com.pm.usedmarketservice.model.Rating;

import java.time.Instant;

public record RatingResponse(Long id, Long tradeId, String raterId, int stars, String comment, Instant createdAt) {
    public static RatingResponse from(Rating r) {
        return new RatingResponse(r.getId(), r.getTradeId(), r.getRaterId(), r.getStars(),
                r.getComment(), r.getCreatedAt());
    }
}