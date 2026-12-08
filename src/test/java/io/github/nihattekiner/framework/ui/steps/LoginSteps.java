package io.github.nihattekiner.framework.ui.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.config.ConfigManager;
import io.github.nihattekiner.framework.context.UiContext;

public class LoginSteps {

    private final UiContext ui;

    public LoginSteps(UiContext ui) {
        this.ui = ui;
    }

    @Given("the customer is on the login page")
    public void theCustomerIsOnTheLoginPage() {
        ui.loginPage().open();
    }

    @Given("the customer is signed in as {string}")
    public void theCustomerIsSignedInAs(String username) {
        ui.loginPage().open();
        ui.loginPage().signIn(username, ConfigManager.uiPassword());
        ui.inventoryPage().waitUntilLoaded();
    }

    @When("the customer signs in as {string}")
    public void theCustomerSignsInAs(String username) {
        ui.markSignInStarted();
        ui.loginPage().signIn(username, ConfigManager.uiPassword());
    }

    @When("the customer signs in with username {string} and password {string}")
    public void theCustomerSignsInWith(String username, String password) {
        ui.loginPage().signIn(username, password);
    }

    @Then("the product catalogue is displayed")
    public void theProductCatalogueIsDisplayed() {
        assertThat(ui.inventoryPage().waitUntilLoaded().isDisplayed())
                .as("product catalogue visible after sign-in")
                .isTrue();
    }

    @Then("the login error {string} is shown")
    public void theLoginErrorIsShown(String expectedMessage) {
        assertThat(ui.loginPage().errorMessage()).isEqualTo(expectedMessage);
    }

    @Then("the login page is displayed")
    public void theLoginPageIsDisplayed() {
        assertThat(ui.loginPage().isDisplayed()).as("login form visible").isTrue();
    }
}
