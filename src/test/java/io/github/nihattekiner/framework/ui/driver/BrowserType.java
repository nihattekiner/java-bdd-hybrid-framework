package io.github.nihattekiner.framework.ui.driver;

import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;

/** Browsers supported by {@link DriverFactory}. */
public enum BrowserType {
    CHROME,
    FIREFOX,
    EDGE;

    public static BrowserType from(String value) {
        try {
            return valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException | NullPointerException e) {
            String supported = Arrays.stream(values())
                    .map(type -> type.name().toLowerCase(Locale.ROOT))
                    .collect(Collectors.joining(", "));
            throw new IllegalArgumentException("Unsupported browser '%s'. Supported: %s".formatted(value, supported), e);
        }
    }
}
