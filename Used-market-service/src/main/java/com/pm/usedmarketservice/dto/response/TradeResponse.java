package com.pm.usedmarketservice.dto.response;

import com.pm.usedmarketservice.model.Listing;
import com.pm.usedmarketservice.model.Trade;
import com.pm.usedmarketservice.model.TradeStatus;
import com.pm.usedmarketservice.util.MoneyUtil;

import java.time.Instant;

public record TradeResponse(
        Long id,
        Long listingId,
        String item,
        String buyerId,
        String sellerId,
        TradeStatus status,
        String price,
        String currency,
        String carrier,
        String trackingNumber,
        String proofUrl,
        Instant shippedAt,
        Instant completedAt,
        Instant createdAt) {

    public static TradeResponse from(Trade t) {
        Listing l = t.getListing();
        return new TradeResponse(
                t.getId(),
                l.getId(),
                l.getProductBrand() + " " + l.getProductModel(),
                t.getBuyerId(),
                t.getSellerId(),
                t.getStatus(),
                MoneyUtil.toMajorString(t.getPriceMinor(), t.getCurrency()),
                t.getCurrency(),
                t.getCarrier(),
                t.getTrackingNumber(),
                t.getProofAssetId() == null ? null : "/api/media/" + t.getProofAssetId() + "?size=medium",
                t.getShippedAt(),
                t.getCompletedAt(),
                t.getCreatedAt());
    }
}