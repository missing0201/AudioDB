package com.pm.usedmarketservice.dto.response;

import com.pm.usedmarketservice.model.*;
import com.pm.usedmarketservice.util.MoneyUtil;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ListingResponse(
        Long id,
        Seller seller,
        Product product,
        String description,
        ItemCondition condition,
        String price,
        String currency,
        String country,
        String city,
        ListingStatus status,
        List<Photo> photos,
        Instant createdAt) {

    public record Seller(String id, String name) {}
    public record Product(ProductType type, Long id, String brand, String model) {}
    public record Photo(UUID id, String thumbUrl, String mediumUrl) {}

    public static ListingResponse from(Listing l) {
        List<Photo> photos = l.getPhotoAssetIds().stream()
                .map(id -> new Photo(id, "/api/media/" + id + "?size=thumb", "/api/media/" + id + "?size=medium"))
                .toList();
        return new ListingResponse(
                l.getId(),
                new Seller(l.getSellerId(), l.getSellerName()),
                new Product(l.getProductType(), l.getProductId(), l.getProductBrand(), l.getProductModel()),
                l.getDescription(),
                l.getItemCondition(),
                MoneyUtil.toMajorString(l.getPriceMinor(), l.getCurrency()),
                l.getCurrency(),
                l.getCountry(),
                l.getCity(),
                l.getStatus(),
                photos,
                l.getCreatedAt());
    }
}