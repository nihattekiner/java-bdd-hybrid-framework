package io.github.nihattekiner.framework.ui.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.config.ConfigManager;
import io.github.nihattekiner.framework.context.UiContext;
import io.github.nihattekiner.framework.support.TestText;

/**
 * Step definitions for signing in: the Java code behind the sentences in {@code login.feature}.
 *
 * <p>Each method is linked to one Gherkin sentence by its {@code @Given/@When/@Then} annotation and
 * delegates the browser work to {@code LoginPage} / {@code InventoryPage}.
 */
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

    @When("the customer signs in as {string} using the Enter key")
    public void theCustomerSignsInUsingTheEnterKey(String username) {
        ui.loginPage().signInWithEnterKey(username, ConfigManager.uiPassword());
    }

    @When("the customer signs in with username {string} and password {string}")
    public void theCustomerSignsInWith(String username, String password) {
        ui.loginPage().signIn(TestText.expand(username), TestText.expand(password));
    }

    @When("the customer opens {string} without signing in")
    public void theCustomerOpensWithoutSigningIn(String path) {
        ui.loginPage().openPath(path);
    }

    @When("the customer dismisses the login error")
    public void theCustomerDismissesTheLoginError() {
        ui.loginPage().dismissError();
    }

    @Then("the product catalogue is displayed")
    public void theProductCatalogueIsDisplayed() {
        assertThat(ui.inventoryPage().waitUntilLoaded().isDisplayed())
                .as("product catalogue visible")
                .isTrue();
    }

    @Then("the login error {string} is shown")
    public void theLoginErrorIsShown(String expectedMessage) {
        assertThat(ui.loginPage().errorMessage()).isEqualTo(expectedMessage);
    }

    @Then("no login error is shown")
    public void noLoginErrorIsShown() {
        assertThat(ui.loginPage().isErrorGone()).as("login error hidden").isTrue();
    }

    @Then("the login page is displayed")
    public void theLoginPageIsDisplayed() {
        assertThat(ui.loginPage().isDisplayed()).as("login form visible").isTrue();
    }

    @Then("the password field masks the input")
    public void thePasswordFieldMasksTheInput() {
        assertThat(ui.loginPage().passwordFieldType()).as("password field type").isEqualTo("password");
    }
}
