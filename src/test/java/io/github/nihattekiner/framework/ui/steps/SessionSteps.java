package io.github.nihattekiner.framework.ui.steps;

import static org.assertj.core.api.Assertions.assertThat;

import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.context.UiContext;

/**
 * Step definitions for signing out, resetting the app and the burger menu ({@code session.feature}).
 */
public class SessionSteps {

    private final UiContext ui;

    public SessionSteps(UiContext ui) {
        this.ui = ui;
    }

    @When("the customer signs out")
    public void theCustomerSignsOut() {
        ui.header().logout();
    }

    @When("the customer resets the app state")
    public void theCustomerResetsTheAppState() {
        ui.header().resetAppState();
    }

    @When("the customer goes back in the browser")
    public void theCustomerGoesBackInTheBrowser() {
        ui.header().goBackInBrowser();
    }

    @When("the customer opens All Items from the menu")
    public void theCustomerOpensAllItemsFromTheMenu() {
        ui.header().openAllItems();
    }

    @Then("the About link points to {string}")
    public void theAboutLinkPointsTo(String expectedHost) {
        assertThat(ui.header().aboutLinkTarget()).as("About link").contains(expectedHost);
    }
}
