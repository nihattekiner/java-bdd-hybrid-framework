package io.github.nihattekiner.framework.api.client;

/**
 * How a write request (PUT, PATCH, DELETE) proves who is calling.
 *
 * <ul>
 *     <li>{@link #VALID}: a real token from {@code POST /auth}, sent as a {@code token} cookie</li>
 *     <li>{@link #BASIC}: the alternative restful-booker accepts, an {@code Authorization: Basic ...} header</li>
 *     <li>{@link #INVALID}: a made-up token, used by negative tests</li>
 *     <li>{@link #NONE}: no credentials at all, used by negative tests</li>
 * </ul>
 */
public enum AuthMode {
    VALID,
    BASIC,
    INVALID,
    NONE
}
