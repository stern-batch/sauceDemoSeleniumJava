package com.saucedemo.utils;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Money {
    private Money() {}

    private static final Pattern AMOUNT = Pattern.compile("\\$(\\d+(?:\\.\\d{1,2})?)");

    /** Parses "$29.99", "Item total: $29.99", "Tax: $2.40" into integer cents to avoid float drift. */
    public static int toCents(String text) {
        Matcher m = AMOUNT.matcher(text == null ? "" : text);
        if (!m.find()) throw new IllegalArgumentException("No currency amount found in: \"" + text + "\"");
        return new BigDecimal(m.group(1)).movePointRight(2).intValueExact();
    }
}
