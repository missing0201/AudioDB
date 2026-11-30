package com.pm.usedmarketservice.service;

import com.pm.usedmarketservice.dto.request.CreateRatingRequest;
import com.pm.usedmarketservice.dto.response.PageResponse;
import com.pm.usedmarketservice.dto.response.RatingResponse;
import com.pm.usedmarketservice.dto.response.UserRatingsResponse;
import com.pm.usedmarketservice.exception.RatingNotAllowedException;
import com.pm.usedmarketservice.exception.RatingNotFoundException;
import com.pm.usedmarketservice.exception.TradeNotFoundException;
import com.pm.usedmarketservice.model.Rating;
import com.pm.usedmarketservice.model.Trade;
import com.pm.usedmarketservice.model.TradeStatus;
import com.pm.usedmarketservice.repository.RatingRepository;
import com.pm.usedmarketservice.repository.TradeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
public class RatingService {

    private final RatingRepository ratings;
    private final TradeRepository trades;

    public RatingService(RatingRepository ratings, TradeRepository trades) {
        this.ratings = ratings;
        this.trades = trades;
    }

    @Transactional
    public RatingResponse create(CreateRatingRequest request, String raterId) {
        Trade trade = trades.findById(request.tradeId())
                .orElseThrow(() -> new TradeNotFoundException(request.tradeId()));

        boolean isBuyer = trade.getBuyerId().equals(raterId);
        boolean isSeller = trade.getSellerId().equals(raterId);
        if (!isBuyer && !isSeller) {
            throw new TradeNotFoundException(request.tradeId());   // do not reveal the trade
        }
        if (trade.getStatus() != TradeStatus.COMPLETED) {
            throw new RatingNotAllowedException("You can rate once the trade is completed");
        }
        if (ratings.existsByTradeIdAndRaterId(trade.getId(), raterId)) {
            throw new RatingNotAllowedException("You have already rated this trade");
        }

        Rating rating = new Rating();
        rating.setTradeId(trade.getId());
        rating.setRaterId(raterId);
        rating.setRateeId(isBuyer ? trade.getSellerId() : trade.getBuyerId());   // set by the server
        rating.setStars(request.stars().shortValue());
        String comment = request.comment() == null ? null : request.comment().trim();
        rating.setComment(comment == null || comment.isEmpty() ? null : comment);
        return RatingResponse.from(ratings.save(rating));
    }

    @Transactional(readOnly = true)
    public UserRatingsResponse forUser(String userId, int page, int size) {
        PageRequest pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), 50));
        Page<Rating> result = ratings.findByRateeIdOrderByCreatedAtDesc(userId, pageable);

        long count = ratings.countByRateeId(userId);
        Double avg = count == 0 ? null : ratings.averageFor(userId);
        BigDecimal average = avg == null ? null
                : BigDecimal.valueOf(avg).setScale(2, RoundingMode.HALF_UP);

        PageResponse<RatingResponse> items = new PageResponse<>(
                result.map(RatingResponse::from).getContent(),
                result.getNumber(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return new UserRatingsResponse(userId, average, count, items);
    }

    @Transactional
    public void adminDelete(Long id) {
        Rating rating = ratings.findById(id).orElseThrow(() -> new RatingNotFoundException(id));
        ratings.delete(rating);
    }
}