package io.github.nihattekiner.framework.ui.steps;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.github.nihattekiner.framework.context.UiContext;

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

    @When("the customer adds the following products to the cart:")
    public void theCustomerAddsProducts(List<String> products) {
        products.forEach(ui.inventoryPage()::addToCart);
    }

    @Given("the customer has added the following products to the cart:")
    public void theCustomerHasAddedProducts(List<String> products) {
        theCustomerAddsProducts(products);
    }

    @When("the customer removes {string} from the catalogue")
    public void theCustomerRemovesFromTheCatalogue(String product) {
        ui.inventoryPage().removeFromCart(product);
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
