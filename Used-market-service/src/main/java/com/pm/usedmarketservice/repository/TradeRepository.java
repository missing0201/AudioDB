package com.pm.usedmarketservice.repository;

import com.pm.usedmarketservice.model.Trade;
import com.pm.usedmarketservice.model.TradeStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TradeRepository extends JpaRepository<Trade, Long> {
    List<Trade> findByBuyerIdOrSellerIdOrderByCreatedAtDesc(String buyerId, String sellerId);
    List<Trade> findByListingIdAndStatus(Long listingId, TradeStatus status);
    boolean existsByListingId(Long listingId);
    boolean existsByListingIdAndBuyerIdAndStatus(Long listingId, String buyerId, TradeStatus status);
}