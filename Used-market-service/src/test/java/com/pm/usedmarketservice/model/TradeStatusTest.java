package com.pm.usedmarketservice.model;

import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import static com.pm.usedmarketservice.model.TradeStatus.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TradeStatusTest {

    @Test
    void onlyTheDocumentedMovesAreAllowed() {
        Map<TradeStatus, Set<TradeStatus>> allowed = new EnumMap<>(TradeStatus.class);
        allowed.put(REQUESTED, EnumSet.of(ACCEPTED, DECLINED, CANCELLED));
        allowed.put(ACCEPTED, EnumSet.of(SHIPPED, CANCELLED));
        allowed.put(SHIPPED, EnumSet.of(COMPLETED));
        allowed.put(COMPLETED, EnumSet.noneOf(TradeStatus.class));
        allowed.put(DECLINED, EnumSet.noneOf(TradeStatus.class));
        allowed.put(CANCELLED, EnumSet.noneOf(TradeStatus.class));

        for (TradeStatus from : TradeStatus.values()) {
            for (TradeStatus to : TradeStatus.values()) {
                assertEquals(allowed.get(from).contains(to), from.canMoveTo(to),
                        from + " -> " + to);
            }
        }
    }
}