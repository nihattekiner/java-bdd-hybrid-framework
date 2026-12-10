package io.github.nihattekiner.framework.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * The page of a single product ({@code /inventory-item.html?id=N}), opened by clicking a product name.
 *
 * <p>Shows the product's name, description and price, with its own "Add to cart" and
 * "Back to products" buttons.
 */
public class ProductDetailsPage extends BasePage {

    private static final By NAME = By.className("inventory_details_name");
    private static final By PRICE = By.className("inventory_details_price");
    private static final By ADD_TO_CART = By.cssSelector("button[id^='add-to-cart']");
    private static final By BACK_TO_PRODUCTS = By.id("back-to-products");

    public ProductDetailsPage(WebDriver driver) {
        super(driver);
    }

    /** Returns the product name shown in large type. */
    public String name() {
        return text(NAME);
    }

    /** Returns the price label, e.g. "$29.99". */
    public String price() {
        return text(PRICE);
    }

    /** Clicks "Add to cart" on the details page. */
    public void addToCart() {
        click(ADD_TO_CART);
    }

    /** Clicks "Back to products" to return to the catalogue. */
    public void backToProducts() {
        click(BACK_TO_PRODUCTS);
    }
}
