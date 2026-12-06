package com.saucedemo.utils;

import java.math.BigDecimal;

/** Converts UI price labels such as "$29.99" or "Total: $43.18" into BigDecimal for exact comparisons. */
public final class PriceUtils {

    private PriceUtils() {
    }

    public static BigDecimal parse(String text) {
        String numeric = text.replaceAll("[^0-9.]", "");
        return new BigDecimal(numeric);
    }
}
