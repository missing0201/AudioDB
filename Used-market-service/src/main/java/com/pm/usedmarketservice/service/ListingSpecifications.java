package com.pm.usedmarketservice.service;

import com.pm.usedmarketservice.model.*;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ListingSpecifications {
    private ListingSpecifications() {}

    public static Specification<Listing> filter(ProductType productType, Long productId,
                                                ItemCondition condition, String country,
                                                String currency, Long minMinor, Long maxMinor,
                                                ListingStatus status) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();
            if (productType != null) p.add(cb.equal(root.get("productType"), productType));
            if (productId != null)   p.add(cb.equal(root.get("productId"), productId));
            if (condition != null)   p.add(cb.equal(root.get("itemCondition"), condition));
            if (country != null)     p.add(cb.equal(root.get("country"), country));
            if (currency != null)    p.add(cb.equal(root.get("currency"), currency));
            if (minMinor != null)    p.add(cb.greaterThanOrEqualTo(root.get("priceMinor"), minMinor));
            if (maxMinor != null)    p.add(cb.lessThanOrEqualTo(root.get("priceMinor"), maxMinor));
            if (status != null)      p.add(cb.equal(root.get("status"), status));
            return cb.and(p.toArray(new Predicate[0]));
        };
    }
}