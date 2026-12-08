package io.github.nihattekiner.framework.api.client;

import java.util.ArrayList;
import java.util.List;

/**
 * Buffers the HTTP exchanges of the current scenario (one buffer per thread).
 *
 * <p>Nothing is printed while a scenario runs. {@code ApiHooks} dumps the buffer only when the
 * scenario fails, which keeps passing runs readable and failing runs fully diagnosable.
 */
public final class ApiExchangeRecorder {

    private static final ThreadLocal<List<String>> EXCHANGES = ThreadLocal.withInitial(ArrayList::new);

    private ApiExchangeRecorder() {
    }

    public static void record(String exchange) {
        EXCHANGES.get().add(exchange);
    }

    public static List<String> exchanges() {
        return List.copyOf(EXCHANGES.get());
    }

    public static void clear() {
        EXCHANGES.remove();
    }
}
