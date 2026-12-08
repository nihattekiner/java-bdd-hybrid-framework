package io.github.nihattekiner.framework.api.client;

/** How a write request authenticates. Negative tests use {@link #NONE} and {@link #INVALID}. */
public enum AuthMode {
    VALID,
    INVALID,
    NONE
}
