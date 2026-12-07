package com.pm.usedmarketservice.service;

import com.pm.usedmarketservice.client.MediaClient;
import com.pm.usedmarketservice.dto.request.ShipRequest;
import com.pm.usedmarketservice.dto.response.TradeResponse;
import com.pm.usedmarketservice.exception.*;
import com.pm.usedmarketservice.model.*;
import com.pm.usedmarketservice.repository.ListingRepository;
import com.pm.usedmarketservice.repository.TradeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class TradeService {

    private final TradeRepository trades;
    private final ListingRepository listings;
    private final MediaClient media;

    public TradeService(TradeRepository trades, ListingRepository listings, MediaClient media) {
        this.trades = trades;
        this.listings = listings;
        this.media = media;
    }

    /** Buyer asks to buy a listing. */
    @Transactional
    public TradeResponse request(Long listingId, String buyerId) {
        Listing listing = listings.findById(listingId)
                .orElseThrow(() -> new ListingNotFoundException(listingId));
        if (listing.getStatus() != ListingStatus.ACTIVE) {
            throw new ListingStateException("This listing is not available");
        }
        if (listing.getSellerId().equals(buyerId)) {
            throw new InvalidListingException("You cannot buy your own listing");
        }
        if (trades.existsByListingIdAndBuyerIdAndStatus(listingId, buyerId, TradeStatus.REQUESTED)) {
            throw new ListingStateException("You already have a pending request for this listing");
        }

        Trade trade = new Trade();
        trade.setListing(listing);
        trade.setBuyerId(buyerId);
        trade.setSellerId(listing.getSellerId());
        trade.setStatus(TradeStatus.REQUESTED);
        trade.setPriceMinor(listing.getPriceMinor());   // price is frozen at request time
        trade.setCurrency(listing.getCurrency());
        return TradeResponse.from(trades.save(trade));
    }

    /** Seller accepts: the listing is reserved and other pending requests are declined. */
    @Transactional
    public TradeResponse accept(Long id, String userId) {
        Trade trade = findForParticipant(id, userId, false);
        requireSeller(trade, userId);
        Listing listing = trade.getListing();
        if (listing.getStatus() != ListingStatus.ACTIVE) {
            throw new ListingStateException("The listing is no longer available");
        }
        // Claim the listing row first. Two accepts at once then queue on the same row and the loser
        // gets a 409; updating the trades first made them deadlock on each other's trade.
        listing.setStatus(ListingStatus.RESERVED);
        listings.flush();
        move(trade, TradeStatus.ACCEPTED);

        for (Trade other : trades.findByListingIdAndStatus(listing.getId(), TradeStatus.REQUESTED)) {
            if (!other.getId().equals(trade.getId())) {
                move(other, TradeStatus.DECLINED);
            }
        }
        return TradeResponse.from(trade);
    }

    @Transactional
    public TradeResponse decline(Long id, String userId) {
        Trade trade = findForParticipant(id, userId, false);
        requireSeller(trade, userId);
        move(trade, TradeStatus.DECLINED);
        return TradeResponse.from(trade);
    }

    /** Buyer or seller can cancel before the item has shipped. */
    @Transactional
    public TradeResponse cancel(Long id, String userId) {
        Trade trade = findForParticipant(id, userId, false);
        boolean wasAccepted = trade.getStatus() == TradeStatus.ACCEPTED;
        move(trade, TradeStatus.CANCELLED);
        if (wasAccepted && trade.getListing().getStatus() == ListingStatus.RESERVED) {
            trade.getListing().setStatus(ListingStatus.ACTIVE);
        }
        return TradeResponse.from(trade);
    }

    /** Seller adds carrier, tracking number and a postage proof photo. */
    @Transactional
    public TradeResponse ship(Long id, ShipRequest request, String userId, String token) {
        Trade trade = findForParticipant(id, userId, false);
        requireSeller(trade, userId);
        if (!trade.getStatus().canMoveTo(TradeStatus.SHIPPED)) {
            throw new InvalidTradeTransitionException("Only an accepted trade can be shipped");
        }

        // Media-service only lets the owner do these, so they also prove the file is the seller's.
        media.confirm(request.proofAssetId(), "POSTAGE_PROOF", token);
        media.grant(request.proofAssetId(), trade.getBuyerId(), token);

        trade.setCarrier(request.carrier().trim());
        trade.setTrackingNumber(request.trackingNumber().trim());
        trade.setProofAssetId(request.proofAssetId());
        trade.setShippedAt(Instant.now());
        move(trade, TradeStatus.SHIPPED);
        return TradeResponse.from(trade);
    }

    /** Buyer confirms the item arrived. */
    @Transactional
    public TradeResponse confirm(Long id, String userId) {
        Trade trade = findForParticipant(id, userId, false);
        if (!trade.getBuyerId().equals(userId)) {
            throw new NotAllowedException("Only the buyer can confirm receipt");
        }
        move(trade, TradeStatus.COMPLETED);
        trade.setCompletedAt(Instant.now());
        trade.getListing().setStatus(ListingStatus.SOLD);
        return TradeResponse.from(trade);
    }

    @Transactional(readOnly = true)
    public TradeResponse get(Long id, String userId, boolean admin) {
        return TradeResponse.from(findForParticipant(id, userId, admin));
    }

    @Transactional(readOnly = true)
    public List<TradeResponse> mine(String userId) {
        return trades.findByBuyerIdOrSellerIdOrderByCreatedAtDesc(userId, userId).stream()
                .map(TradeResponse::from)
                .toList();
    }

    // ---- helpers ----

    /** Non-participants get "not found", so trade ids cannot be probed. */
    private Trade findForParticipant(Long id, String userId, boolean admin) {
        Trade trade = trades.findById(id).orElseThrow(() -> new TradeNotFoundException(id));
        boolean participant = trade.getBuyerId().equals(userId) || trade.getSellerId().equals(userId);
        if (!participant && !admin) throw new TradeNotFoundException(id);
        return trade;
    }

    private void requireSeller(Trade trade, String userId) {
        if (!trade.getSellerId().equals(userId)) {
            throw new NotAllowedException("Only the seller can do this");
        }
    }

    private void move(Trade trade, TradeStatus next) {
        if (!trade.getStatus().canMoveTo(next)) {
            throw new InvalidTradeTransitionException(
                    "A " + trade.getStatus() + " trade cannot become " + next);
        }
        trade.setStatus(next);
    }
}