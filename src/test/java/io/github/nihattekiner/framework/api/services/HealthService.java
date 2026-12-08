package io.github.nihattekiner.framework.api.services;

import static io.restassured.RestAssured.given;

import io.github.nihattekiner.framework.api.client.SpecFactory;
import io.restassured.response.Response;

/** Client for the {@code /ping} health check. */
public class HealthService {

    public Response ping() {
        return given().spec(SpecFactory.request()).get("/ping");
    }
}
