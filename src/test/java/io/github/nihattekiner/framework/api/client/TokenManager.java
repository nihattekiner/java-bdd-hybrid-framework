package io.github.nihattekiner.framework.api.client;

import java.time.Duration;
import java.time.Instant;

import io.github.nihattekiner.framework.api.services.AuthService;
import io.github.nihattekiner.framework.config.ConfigManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Caches the restful-booker auth token for all scenarios and threads.
 *
 * <p>Requesting a token per write call would double the traffic to a slow shared demo API. The token is
 * fetched once, reused until the configured TTL expires (the API wipes its data periodically, which can
 * invalidate tokens), and access is synchronised because scenarios run in parallel.
 */
public final class TokenManager {

    private static final Logger LOG = LoggerFactory.getLogger(TokenManager.class);
    private static final AuthService AUTH_SERVICE = new AuthService();

    private static String token;
    private static Instant fetchedAt;

    private TokenManager() {
    }

    public static synchronized String token() {
        if (token == null || isExpired()) {
            LOG.info("Requesting a new auth token");
            token = AUTH_SERVICE.fetchToken();
            fetchedAt = Instant.now();
        }
        return token;
    }

    public static synchronized void invalidate() {
        token = null;
        fetchedAt = null;
    }

    private static boolean isExpired() {
        Duration ttl = Duration.ofMinutes(ConfigManager.getInt("api.token.ttl.minutes"));
        return fetchedAt == null || Instant.now().isAfter(fetchedAt.plus(ttl));
    }
}
