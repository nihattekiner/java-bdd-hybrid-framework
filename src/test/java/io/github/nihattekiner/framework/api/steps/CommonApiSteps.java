package io.github.nihattekiner.framework.api.steps;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Then;
import io.github.nihattekiner.framework.context.ApiContext;
import io.restassured.response.Response;

/** Assertions shared by every API feature. */
public class CommonApiSteps {

    private static final int MAX_BODY_IN_MESSAGE = 300;

    private final ApiContext api;

    public CommonApiSteps(ApiContext api) {
        this.api = api;
    }

    @Then("the response status is {int}")
    public void theResponseStatusIs(int expectedStatus) {
        Response response = api.response();
        assertThat(response.statusCode())
                .as("HTTP status, response body: %s", abbreviatedBody(response))
                .isEqualTo(expectedStatus);
    }

    @Then("the response status is {int} or {int}")
    public void theResponseStatusIsEither(int first, int second) {
        Response response = api.response();
        assertThat(response.statusCode())
                .as("HTTP status, response body: %s", abbreviatedBody(response))
                .isIn(first, second);
    }

    @Then("the response status is not a success")
    public void theResponseStatusIsNotASuccess() {
        Response response = api.response();
        assertThat(response.statusCode())
                .as("HTTP status, response body: %s", abbreviatedBody(response))
                .matches(code -> code < 200 || code >= 300, "is not a 2xx status");
    }

    @Then("the response matches the {string} schema")
    public void theResponseMatchesTheSchema(String schemaFile) {
        api.response().then().assertThat().body(matchesJsonSchemaInClasspath("schemas/" + schemaFile));
    }

    static String abbreviatedBody(Response response) {
        String body = response.getBody().asString();
        if (body == null) {
            return "<empty>";
        }
        return body.length() <= MAX_BODY_IN_MESSAGE ? body : body.substring(0, MAX_BODY_IN_MESSAGE) + "...";
    }
}
