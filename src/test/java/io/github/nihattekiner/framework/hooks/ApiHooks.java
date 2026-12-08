package io.github.nihattekiner.framework.hooks;

import java.util.List;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.github.nihattekiner.framework.api.client.ApiExchangeRecorder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Failure-only HTTP logging for scenarios tagged {@code @api}. */
public class ApiHooks {

    private static final Logger LOG = LoggerFactory.getLogger(ApiHooks.class);

    @Before("@api")
    public void resetExchangeBuffer() {
        ApiExchangeRecorder.clear();
    }

    @After("@api")
    public void attachExchangesOnFailure(Scenario scenario) {
        try {
            List<String> exchanges = ApiExchangeRecorder.exchanges();
            if (scenario.isFailed() && !exchanges.isEmpty()) {
                String log = String.join("\n", exchanges);
                LOG.warn("Scenario '{}' failed. HTTP exchanges:\n{}", scenario.getName(), log);
                scenario.attach(log, "text/plain", "HTTP exchanges");
            }
        } finally {
            ApiExchangeRecorder.clear();
        }
    }
}
