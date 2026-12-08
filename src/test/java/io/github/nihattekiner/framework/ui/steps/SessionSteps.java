package io.github.nihattekiner.framework.ui.steps;

import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.context.UiContext;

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
}
