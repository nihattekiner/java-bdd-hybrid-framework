package io.github.nihattekiner.framework.api.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.api.services.HealthService;
import io.github.nihattekiner.framework.context.ApiContext;

/**
 * Step definitions for the {@code /ping} health check ({@code health.feature}).
 */
public class HealthSteps {

    private final ApiContext api;
    private final HealthService healthService;

    public HealthSteps(ApiContext api, HealthService healthService) {
        this.api = api;
        this.healthService = healthService;
    }

    @When("the client checks the service health")
    public void theClientChecksTheServiceHealth() {
        api.setLastResponse(healthService.ping());
    }

    /** Any 2xx counts as "up"; the exact code is asserted separately in BUG-API-002. */
    @Then("the service reports it is up")
    public void theServiceReportsItIsUp() {
        assertThat(api.response().statusCode()).as("health check status").isBetween(200, 299);
    }
}
