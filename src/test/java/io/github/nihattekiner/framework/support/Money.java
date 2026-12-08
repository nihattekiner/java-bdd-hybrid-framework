package io.github.nihattekiner.framework.support;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses money labels such as {@code "$29.99"} or {@code "Item total: $39.98"}. */
public final class Money {

    private static final Pattern AMOUNT = Pattern.compile("(\\d+(?:\\.\\d{1,2})?)");

    private Money() {
    }

    public static BigDecimal parse(String label) {
        Matcher matcher = AMOUNT.matcher(label);
        if (!matcher.find()) {
            throw new IllegalArgumentException("No amount found in '" + label + "'");
        }
        return new BigDecimal(matcher.group(1));
    }
}
