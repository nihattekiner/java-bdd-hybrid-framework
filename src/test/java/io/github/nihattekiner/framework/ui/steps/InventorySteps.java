package io.github.nihattekiner.framework.ui.steps;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.context.UiContext;
import io.github.nihattekiner.framework.ui.pages.InventoryPage;
import org.assertj.core.api.SoftAssertions;

/**
 * Step definitions for the product catalogue and product details page ({@code inventory.feature}).
 */
public class InventorySteps {

    private final UiContext ui;

    public InventorySteps(UiContext ui) {
        this.ui = ui;
    }

    @When("the customer sorts products by {string}")
    public void theCustomerSortsProductsBy(String option) {
        ui.inventoryPage().sortBy(option);
    }

    @Then("the products are sorted by {word} in {word} order")
    public void theProductsAreSortedBy(String field, String direction) {
        boolean descending = switch (direction) {
            case "ascending" -> false;
            case "descending" -> true;
            default -> throw new IllegalArgumentException("Unknown sort direction: " + direction);
        };
        switch (field) {
            case "name" -> {
                List<String> names = ui.inventoryPage().productNames();
                Comparator<String> order = descending ? Comparator.reverseOrder() : Comparator.naturalOrder();
                assertThat(names).as("product names").isSortedAccordingTo(order);
            }
            case "price" -> {
                List<BigDecimal> prices = ui.inventoryPage().productPrices();
                Comparator<BigDecimal> order = descending ? Comparator.reverseOrder() : Comparator.naturalOrder();
                assertThat(prices).as("product prices").isSortedAccordingTo(order);
            }
            default -> throw new IllegalArgumentException("Unknown sort field: " + field);
        }
    }

    @Then("the selected sort option is {string}")
    public void theSelectedSortOptionIs(String option) {
        assertThat(ui.inventoryPage().selectedSortOption()).isEqualTo(option);
    }

    @Then("the catalogue shows {int} products")
    public void theCatalogueShowsProducts(int expectedCount) {
        assertThat(ui.inventoryPage().productNames()).as("products in the catalogue").hasSize(expectedCount);
    }

    @Then("every product has a name, a price and an image")
    public void everyProductHasANamePriceAndImage() {
        InventoryPage page = ui.inventoryPage();
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(page.productNames()).as("names").allSatisfy(name -> assertThat(name).isNotBlank());
        softly.assertThat(page.productPrices()).as("prices").allSatisfy(price -> assertThat(price).isPositive());
        softly.assertThat(page.productImageSources()).as("images").allSatisfy(src -> assertThat(src).isNotBlank());
        softly.assertAll();
    }

    @When("the customer adds the following products to the cart:")
    public void theCustomerAddsProducts(List<String> products) {
        products.forEach(ui.inventoryPage()::addToCart);
    }

    @Given("the customer has added the following products to the cart:")
    public void theCustomerHasAddedProducts(List<String> products) {
        theCustomerAddsProducts(products);
    }

    @When("the customer adds all products to the cart")
    public void theCustomerAddsAllProducts() {
        ui.inventoryPage().productNames().forEach(ui.inventoryPage()::addToCart);
    }

    @When("the customer removes {string} from the catalogue")
    public void theCustomerRemovesFromTheCatalogue(String product) {
        ui.inventoryPage().removeFromCart(product);
    }

    @Then("the button of {string} reads {string}")
    public void theButtonOfReads(String product, String expectedText) {
        assertThat(ui.inventoryPage().buttonTextOf(product, expectedText)).isEqualTo(expectedText);
    }

    @When("the customer opens the product {string}")
    public void theCustomerOpensTheProduct(String product) {
        ui.inventoryPage().openProduct(product);
    }

    @Then("the product details show {string} priced at {string}")
    public void theProductDetailsShow(String name, String price) {
        SoftAssertions softly = new SoftAssertions();
        softly.assertThat(ui.productDetailsPage().name()).as("product name").isEqualTo(name);
        softly.assertThat(ui.productDetailsPage().price()).as("product price").isEqualTo(price);
        softly.assertAll();
    }

    @When("the customer adds the product to the cart from its details page")
    public void theCustomerAddsFromDetailsPage() {
        ui.productDetailsPage().addToCart();
    }

    @When("the customer goes back to the products")
    public void theCustomerGoesBackToTheProducts() {
        ui.productDetailsPage().backToProducts();
    }

    @When("the customer refreshes the page")
    public void theCustomerRefreshesThePage() {
        ui.header().refreshPage();
        ui.inventoryPage().waitUntilLoaded();
    }

    @When("the customer opens the product catalogue directly")
    public void theCustomerOpensTheCatalogueDirectly() {
        ui.inventoryPage().openDirectly();
    }

    @Then("the cart badge shows {int}")
    public void theCartBadgeShows(int expectedCount) {
        assertThat(ui.header().cartBadgeCount()).as("cart badge").isEqualTo(expectedCount);
    }
}
