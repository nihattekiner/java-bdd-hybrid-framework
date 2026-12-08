package io.github.nihattekiner.framework.api.services;

import static io.restassured.RestAssured.given;

import io.github.nihattekiner.framework.api.client.SpecFactory;
import io.github.nihattekiner.framework.api.models.AuthRequest;
import io.github.nihattekiner.framework.api.models.AuthResponse;
import io.github.nihattekiner.framework.config.ConfigManager;
import io.restassured.response.Response;

/** Client for the {@code /auth} resource. */
public class AuthService {

    private static final String AUTH = "/auth";

    public Response createToken(String username, String password) {
        return given()
                .spec(SpecFactory.request())
                .body(new AuthRequest(username, password))
                .post(AUTH);
    }

    /** Fetches a token with the configured credentials; fails fast when the API refuses them. */
    public String fetchToken() {
        AuthResponse response = createToken(ConfigManager.get("api.username"), ConfigManager.get("api.password"))
                .then()
                .spec(SpecFactory.okJson())
                .extract()
                .as(AuthResponse.class);
        if (response.getToken() == null) {
            throw new IllegalStateException("restful-booker refused the configured credentials: " + response.getReason());
        }
        return response.getToken();
    }
}
