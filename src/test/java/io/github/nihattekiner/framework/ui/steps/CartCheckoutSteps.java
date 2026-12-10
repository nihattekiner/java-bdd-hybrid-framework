package io.github.nihattekiner.framework.ui.steps;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import io.cucumber.datatable.DataTable;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.context.UiContext;
import io.github.nihattekiner.framework.support.Money;
import io.github.nihattekiner.framework.support.TestText;
import io.github.nihattekiner.framework.ui.pages.CartPage.CartLine;
import io.github.nihattekiner.framework.ui.pages.CheckoutOverviewPage;
import net.datafaker.Faker;

/**
 * Step definitions for the cart and the three checkout pages ({@code cart.feature}, {@code checkout.feature}).
 */
public class CartCheckoutSteps {

    private final UiContext ui;
    private final Faker faker = new Faker();

    public CartCheckoutSteps(UiContext ui) {
        this.ui = ui;
    }

    // ------------------------------------------------------------------ cart

    @Given("the customer opens the cart")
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

    @Then("every product in the cart has quantity 1")
    public void everyProductInTheCartHasQuantityOne() {
        assertThat(ui.cartPage().quantities()).isNotEmpty().containsOnly("1");
    }

    @Then("the cart has no products")
    public void theCartHasNoProducts() {
        assertThat(ui.cartPage().lines()).as("cart rows").isEmpty();
    }

    @When("the customer removes {string} from the cart")
    public void theCustomerRemovesFromTheCart(String product) {
        ui.cartPage().remove(product);
    }

    @When("the customer continues shopping")
    public void theCustomerContinuesShopping() {
        ui.cartPage().continueShopping();
    }

    @When("the customer clicks Checkout")
    public void theCustomerClicksCheckout() {
        ui.cartPage().checkout();
    }

    @Then("the customer is on the cart page")
    public void theCustomerIsOnTheCartPage() {
        assertThat(ui.cartPage().isCurrentPage()).as("cart page is shown, URL: %s", ui.cartPage().currentUrl()).isTrue();
    }

    @Then("the cart is empty")
    public void theCartIsEmpty() {
        assertThat(ui.header().isCartBadgeVisible()).as("cart badge visible").isFalse();
    }

    // ------------------------------------------------------------------ checkout: information

    @Given("the customer proceeds to checkout")
    public void theCustomerProceedsToCheckout() {
        theCustomerOpensTheCart();
        ui.cartPage().checkout();
        ui.checkoutInformationPage().waitUntilLoaded();
    }

    @When("the customer submits the checkout form with first name {string}, last name {string} and postal code {string}")
    public void theCustomerSubmitsTheCheckoutForm(String firstName, String lastName, String postalCode) {
        ui.checkoutInformationPage().enter(TestText.expand(firstName), TestText.expand(lastName), TestText.expand(postalCode));
        ui.checkoutInformationPage().submit();
    }

    @When("the customer submits valid checkout information")
    public void theCustomerSubmitsValidCheckoutInformation() {
        theCustomerSubmitsTheCheckoutForm(faker.name().firstName(), faker.name().lastName(), faker.address().zipCode());
        ui.checkoutOverviewPage().waitUntilLoaded();
    }

    @When("the customer cancels the checkout information step")
    public void theCustomerCancelsTheInformationStep() {
        ui.checkoutInformationPage().cancel();
    }

    @When("the customer dismisses the checkout error")
    public void theCustomerDismissesTheCheckoutError() {
        ui.checkoutInformationPage().dismissError();
    }

    @Then("the checkout error {string} is shown")
    public void theCheckoutErrorIsShown(String expectedMessage) {
        assertThat(ui.checkoutInformationPage().errorMessage()).isEqualTo(expectedMessage);
    }

    @Then("no checkout error is shown")
    public void noCheckoutErrorIsShown() {
        assertThat(ui.checkoutInformationPage().isErrorGone()).as("checkout error hidden").isTrue();
    }

    // ------------------------------------------------------------------ checkout: overview and complete

    @Then("the checkout overview is displayed")
    public void theCheckoutOverviewIsDisplayed() {
        ui.checkoutOverviewPage().waitUntilLoaded();
        assertThat(ui.checkoutOverviewPage().currentUrl()).contains("/checkout-step-two.html");
    }

    @Then("the overview lists the products:")
    public void theOverviewListsTheProducts(List<String> products) {
        assertThat(ui.checkoutOverviewPage().productNames()).containsExactlyElementsOf(products);
    }

    @Then("the item total is {string}")
    public void theItemTotalIs(String expectedAmount) {
        assertThat(ui.checkoutOverviewPage().itemTotal()).isEqualByComparingTo(Money.parse(expectedAmount));
    }

    @Then("the tax is {int}% of the item total")
    public void theTaxIsPercentOfItemTotal(int percent) {
        CheckoutOverviewPage overview = ui.checkoutOverviewPage();
        BigDecimal expectedTax = overview.itemTotal()
                .multiply(BigDecimal.valueOf(percent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        assertThat(overview.tax()).as("tax").isEqualByComparingTo(expectedTax);
    }

    @Then("the order total is {string}")
    public void theOrderTotalIs(String expectedAmount) {
        assertThat(ui.checkoutOverviewPage().total()).isEqualByComparingTo(Money.parse(expectedAmount));
    }

    @Then("the order total equals the item total plus tax")
    public void theOrderTotalEqualsItemTotalPlusTax() {
        CheckoutOverviewPage overview = ui.checkoutOverviewPage();
        BigDecimal expectedTotal = overview.itemTotal().add(overview.tax());
        assertThat(overview.total()).as("order total").isEqualByComparingTo(expectedTotal);
    }

    @When("the customer cancels the checkout overview")
    public void theCustomerCancelsTheOverview() {
        ui.checkoutOverviewPage().cancel();
    }

    @When("the customer finishes the order")
    public void theCustomerFinishesTheOrder() {
        ui.checkoutOverviewPage().waitUntilLoaded().finish();
    }

    @Then("the order confirmation {string} is shown")
    public void theOrderConfirmationIsShown(String expectedMessage) {
        assertThat(ui.checkoutCompletePage().confirmationMessage()).isEqualTo(expectedMessage);
    }

    @When("the customer goes back home")
    public void theCustomerGoesBackHome() {
        ui.checkoutCompletePage().backHome();
    }
}
