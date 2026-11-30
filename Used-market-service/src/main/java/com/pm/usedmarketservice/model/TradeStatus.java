package com.pm.usedmarketservice.model;

public enum TradeStatus {
    REQUESTED, ACCEPTED, SHIPPED, COMPLETED, DECLINED, CANCELLED;

    public boolean canMoveTo(TradeStatus next) {
        return switch (this) {
            case REQUESTED -> next == ACCEPTED || next == DECLINED || next == CANCELLED;
            case ACCEPTED  -> next == SHIPPED || next == CANCELLED;
            case SHIPPED   -> next == COMPLETED;
            case COMPLETED, DECLINED, CANCELLED -> false;
        };
    }
}