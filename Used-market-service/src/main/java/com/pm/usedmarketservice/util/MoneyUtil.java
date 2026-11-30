package com.pm.usedmarketservice.util;

import com.pm.usedmarketservice.exception.InvalidListingException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Locale;

/** Converts between "129.99" and 12999 using each currency's own number of decimals. */
public final class MoneyUtil {
    private MoneyUtil() {}

    public static Currency currency(String code) {
        try {
            return Currency.getInstance(code.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new InvalidListingException("Unknown currency code: " + code);
        }
    }

    private static int digits(Currency c) {
        return Math.max(c.getDefaultFractionDigits(), 0);
    }

    public static long toMinor(BigDecimal amount, String currencyCode) {
        Currency c = currency(currencyCode);
        int digits = digits(c);
        long minor;
        try {
            minor = amount.setScale(digits, RoundingMode.UNNECESSARY)
                    .movePointRight(digits)
                    .longValueExact();
        } catch (ArithmeticException e) {
            throw new InvalidListingException(
                    c.getCurrencyCode() + " allows " + digits + " decimal places and a realistic amount");
        }
        if (minor <= 0) throw new InvalidListingException("Price must be greater than zero");
        return minor;
    }

    /** Exact decimal text, e.g. "129.99" (USD) or "1500" (JPY). */
    public static String toMajorString(long minor, String currencyCode) {
        return BigDecimal.valueOf(minor, digits(currency(currencyCode))).toPlainString();
    }
}