package io.github.nihattekiner.framework.api.client;

import static org.hamcrest.Matchers.lessThan;

import java.util.concurrent.TimeUnit;

import io.github.nihattekiner.framework.config.ConfigManager;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

/**
 * Central place for RestAssured specifications.
 *
 * <p>Services build every request from {@link #request()}, so base URI, JSON headers, timeouts and the
 * failure-only logging filter are defined exactly once.
 */
public final class SpecFactory {

    private SpecFactory() {
    }

    public static RequestSpecification request() {
        int timeoutMs = ConfigManager.getInt("api.timeout.ms");
        RestAssuredConfig config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", timeoutMs)
                        .setParam("http.socket.timeout", timeoutMs));

        return new RequestSpecBuilder()
                .setBaseUri(ConfigManager.apiBaseUrl())
                .setContentType(ContentType.JSON)
                // restful-booker answers 418 to POST /booking unless Accept is exactly "application/json".
                // ContentType.JSON would send "application/json, application/javascript, text/javascript, text/json".
                .setAccept("application/json")
                .setConfig(config)
                .addFilter(new ExchangeRecorderFilter())
                .build();
    }

    /** Expectations for a healthy JSON response, used when a call is a precondition rather than the subject under test. */
    public static ResponseSpecification okJson() {
        long maxResponseTimeMs = ConfigManager.getInt("api.max.response.time.ms");
        return new ResponseSpecBuilder()
                .expectStatusCode(200)
                .expectContentType(ContentType.JSON)
                .expectResponseTime(lessThan(maxResponseTimeMs), TimeUnit.MILLISECONDS)
                .build();
    }
}
