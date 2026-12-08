package io.github.nihattekiner.framework.ui.steps;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.List;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.context.UiContext;
import io.github.nihattekiner.framework.support.Money;
import io.github.nihattekiner.framework.ui.pages.CartPage.CartLine;
import io.github.nihattekiner.framework.ui.pages.CheckoutOverviewPage;
import net.datafaker.Faker;

public class CartCheckoutSteps {

    private final UiContext ui;
    private final Faker faker = new Faker();

    public CartCheckoutSteps(UiContext ui) {
        this.ui = ui;
    }

    @When("the customer opens the cart")
    public void theCustomerOpensTheCart() {
        ui.header().openCart();
        ui.cartPage().waitUntilLoaded();
    }

    @Then("the cart contains:")
    public void theCartContains(DataTable table) {
        List<CartLine> expected = table.asMaps().stream()
                .map(row -> new CartLine(row.get("product"), row.get("price")))
                .toList();
        assertThat(ui.cartPage().lines()).containsExactlyElementsOf(expected);
    }

    @Given("the customer proceeds to checkout")
    public void theCustomerProceedsToCheckout() {
        theCustomerOpensTheCart();
        ui.cartPage().checkout();
        ui.checkoutInformationPage().waitUntilLoaded();
    }

    @When("the customer submits the checkout form with first name {string}, last name {string} and postal code {string}")
    public void theCustomerSubmitsTheCheckoutForm(String firstName, String lastName, String postalCode) {
        ui.checkoutInformationPage().enter(firstName, lastName, postalCode);
        ui.checkoutInformationPage().submit();
    }

    @When("the customer submits valid checkout information")
    public void theCustomerSubmitsValidCheckoutInformation() {
        theCustomerSubmitsTheCheckoutForm(faker.name().firstName(), faker.name().lastName(), faker.address().zipCode());
        ui.checkoutOverviewPage().waitUntilLoaded();
    }

    @Then("the checkout error {string} is shown")
    public void theCheckoutErrorIsShown(String expectedMessage) {
        assertThat(ui.checkoutInformationPage().errorMessage()).isEqualTo(expectedMessage);
    }

    @Then("the item total is {string}")
    public void theItemTotalIs(String expectedAmount) {
        assertThat(ui.checkoutOverviewPage().itemTotal()).isEqualByComparingTo(Money.parse(expectedAmount));
    }

    @Then("the order total equals the item total plus tax")
    public void theOrderTotalEqualsItemTotalPlusTax() {
        CheckoutOverviewPage overview = ui.checkoutOverviewPage();
        BigDecimal expectedTotal = overview.itemTotal().add(overview.tax());
        assertThat(overview.total()).as("order total").isEqualByComparingTo(expectedTotal);
    }

    @When("the customer finishes the order")
    public void theCustomerFinishesTheOrder() {
        ui.checkoutOverviewPage().waitUntilLoaded().finish();
    }

    @Then("the order confirmation {string} is shown")
    public void theOrderConfirmationIsShown(String expectedMessage) {
        assertThat(ui.checkoutCompletePage().confirmationMessage()).isEqualTo(expectedMessage);
    }

    @Then("the cart is empty")
    public void theCartIsEmpty() {
        assertThat(ui.header().isCartBadgeVisible()).as("cart badge visible").isFalse();
    }
}
