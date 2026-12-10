package io.github.nihattekiner.framework.api.steps;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.api.models.AuthResponse;
import io.github.nihattekiner.framework.api.services.AuthService;
import io.github.nihattekiner.framework.config.ConfigManager;
import io.github.nihattekiner.framework.context.ApiContext;

/**
 * Step definitions for {@code POST /auth} ({@code auth.feature}).
 */
public class AuthSteps {

    private final ApiContext api;
    private final AuthService authService;

    public AuthSteps(ApiContext api, AuthService authService) {
        this.api = api;
        this.authService = authService;
    }

    @When("the client requests a token with valid credentials")
    public void theClientRequestsATokenWithValidCredentials() {
        api.setLastResponse(authService.createToken(ConfigManager.get("api.username"), ConfigManager.get("api.password")));
    }

    @When("the client requests a token with username {string} and password {string}")
    public void theClientRequestsATokenWith(String username, String password) {
        api.setLastResponse(authService.createToken(username, password));
    }

    @When("the client requests a token with an empty body")
    public void theClientRequestsATokenWithAnEmptyBody() {
        api.setLastResponse(authService.createTokenWithBody(Map.of()));
    }

    @Then("an access token is returned")
    public void anAccessTokenIsReturned() {
        assertThat(tokenFromResponse()).as("token").isNotBlank();
    }

    @Then("no access token is returned")
    public void noAccessTokenIsReturned() {
        assertThat(tokenFromResponse()).as("token").isNull();
    }

    private String tokenFromResponse() {
        try {
            return api.response().as(AuthResponse.class).getToken();
        } catch (RuntimeException notJson) {
            // A correct 401 may come back as plain text; that also means "no token".
            return null;
        }
    }
}
