package io.github.nihattekiner.framework.ui.steps;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.config.ConfigManager;
import io.github.nihattekiner.framework.context.UiContext;
import io.github.nihattekiner.framework.support.TestText;
import io.github.nihattekiner.framework.ui.pages.CheckoutInformationPage;
import org.assertj.core.api.SoftAssertions;

/** Steps that only the @known-bug UI scenarios need. Each one asserts the correct behaviour. */
public class KnownDefectSteps {

    private final UiContext ui;

    public KnownDefectSteps(UiContext ui) {
        this.ui = ui;
    }

    @Then("every product shows a distinct image")
    public void everyProductShowsADistinctImage() {
        List<String> imageSources = ui.inventoryPage().productImageSources();
        assertThat(imageSources).as("product image sources").isNotEmpty().doesNotHaveDuplicates();
    }

    @When("the customer enters first name {string}, last name {string} and postal code {string}")
    public void theCustomerEntersCheckoutInformation(String firstName, String lastName, String postalCode) {
        ui.checkoutInformationPage().enter(TestText.expand(firstName), TestText.expand(lastName), TestText.expand(postalCode));
    }

    @Then("the checkout form shows first name {string}, last name {string} and postal code {string}")
    public void theCheckoutFormShows(String firstName, String lastName, String postalCode) {
        CheckoutInformationPage form = ui.checkoutInformationPage();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(form.firstName()).as("first name field").isEqualTo(firstName);
        softly.assertThat(form.lastName()).as("last name field").isEqualTo(lastName);
        softly.assertThat(form.postalCode()).as("postal code field").isEqualTo(postalCode);
        softly.assertAll();
    }

    @Then("the catalogue shows the following prices:")
    public void theCatalogueShowsPrices(DataTable table) {
        SoftAssertions softly = new SoftAssertions();
        for (Map<String, String> row : table.asMaps()) {
            String product = row.get("product");
            softly.assertThat(ui.inventoryPage().priceOf(product)).as("price of %s", product).isEqualTo(row.get("price"));
        }
        softly.assertAll();
    }

    @Then("the product catalogue is displayed within the acceptable sign-in time")
    public void theCatalogueIsDisplayedWithinTheAcceptableTime() {
        Instant startedAt = ui.signInStartedAt();
        assertThat(startedAt).as("sign-in start time (set by 'the customer signs in as')").isNotNull();

        ui.inventoryPage().waitUntilLoaded();
        long elapsedMs = Duration.between(startedAt, Instant.now()).toMillis();
        long limitMs = ConfigManager.getInt("ui.login.max.duration.ms");

        assertThat(elapsedMs).as("sign-in duration in ms (limit %d ms)", limitMs).isLessThanOrEqualTo(limitMs);
    }
}
