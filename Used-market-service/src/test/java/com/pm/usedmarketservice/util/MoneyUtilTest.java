package com.pm.usedmarketservice.util;

import com.pm.usedmarketservice.exception.InvalidListingException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MoneyUtilTest {

    @Test
    void usdUsesTwoDecimals() {
        assertEquals(12999L, MoneyUtil.toMinor(new BigDecimal("129.99"), "USD"));
        assertEquals("129.99", MoneyUtil.toMajorString(12999L, "USD"));
    }

    @Test
    void jpyHasNoDecimals() {
        assertEquals(1500L, MoneyUtil.toMinor(new BigDecimal("1500"), "JPY"));
        assertEquals("1500", MoneyUtil.toMajorString(1500L, "JPY"));
        assertThrows(InvalidListingException.class,
                () -> MoneyUtil.toMinor(new BigDecimal("15.5"), "JPY"));
    }

    @Test
    void tooManyDecimalsAreRejectedNotRounded() {
        assertThrows(InvalidListingException.class,
                () -> MoneyUtil.toMinor(new BigDecimal("10.999"), "USD"));
    }

    @Test
    void unknownCurrencyIsRejected() {
        assertThrows(InvalidListingException.class,
                () -> MoneyUtil.toMinor(new BigDecimal("10"), "XXQ"));
    }

    @Test
    void zeroOrNegativeIsRejected() {
        assertThrows(InvalidListingException.class,
                () -> MoneyUtil.toMinor(BigDecimal.ZERO, "USD"));
    }
}