package com.pm.usedmarketservice.service;

import com.pm.usedmarketservice.dto.request.CreateRatingRequest;
import com.pm.usedmarketservice.dto.response.RatingResponse;
import com.pm.usedmarketservice.exception.RatingNotAllowedException;
import com.pm.usedmarketservice.exception.TradeNotFoundException;
import com.pm.usedmarketservice.model.Rating;
import com.pm.usedmarketservice.model.Trade;
import com.pm.usedmarketservice.model.TradeStatus;
import com.pm.usedmarketservice.repository.RatingRepository;
import com.pm.usedmarketservice.repository.TradeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock TradeRepository trades;
    @Mock RatingRepository ratings;
    @InjectMocks RatingService service;

    private Trade trade(TradeStatus status) {
        Trade t = new Trade();
        t.setId(1L);
        t.setBuyerId("buyer");
        t.setSellerId("seller");
        t.setStatus(status);
        return t;
    }

    @Test
    void buyerRatesSellerAfterCompletion() {
        when(trades.findById(1L)).thenReturn(Optional.of(trade(TradeStatus.COMPLETED)));
        when(ratings.existsByTradeIdAndRaterId(1L, "buyer")).thenReturn(false);
        when(ratings.save(any(Rating.class))).thenAnswer(i -> i.getArgument(0));

        RatingResponse saved = service.create(new CreateRatingRequest(1L, 5, "  Great  "), "buyer");

        assertEquals(5, saved.stars());
        assertEquals("Great", saved.comment());
        assertEquals(1L, saved.tradeId());
    }

    @Test
    void ratingBeforeCompletionIsRejected() {
        when(trades.findById(1L)).thenReturn(Optional.of(trade(TradeStatus.SHIPPED)));
        assertThrows(RatingNotAllowedException.class,
                () -> service.create(new CreateRatingRequest(1L, 4, null), "buyer"));
        verify(ratings, never()).save(any());
    }

    @Test
    void nonParticipantSeesNotFound() {
        when(trades.findById(1L)).thenReturn(Optional.of(trade(TradeStatus.COMPLETED)));
        assertThrows(TradeNotFoundException.class,
                () -> service.create(new CreateRatingRequest(1L, 4, null), "stranger"));
    }

    @Test
    void secondRatingByTheSamePersonIsRejected() {
        when(trades.findById(1L)).thenReturn(Optional.of(trade(TradeStatus.COMPLETED)));
        when(ratings.existsByTradeIdAndRaterId(1L, "seller")).thenReturn(true);
        assertThrows(RatingNotAllowedException.class,
                () -> service.create(new CreateRatingRequest(1L, 3, null), "seller"));
    }
}