package io.github.nihattekiner.framework.ui.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * The shopping cart page ({@code /cart.html}).
 *
 * <p>Lists the selected products with price and quantity, and offers "Remove", "Continue Shopping" and
 * "Checkout".
 */
public class CartPage extends BasePage {

    private static final By CART_LIST = By.className("cart_list");
    /** Matches the element whose class is exactly "cart_item" (not "cart_item_label"). */
    private static final By CART_ITEM = By.xpath("//div[contains(concat(' ', normalize-space(@class), ' '), ' cart_item ')]");
    private static final By ITEM_NAME = By.className("inventory_item_name");
    private static final By ITEM_PRICE = By.className("inventory_item_price");
    private static final By QUANTITY = By.className("cart_quantity");
    private static final By CHECKOUT = By.id("checkout");
    private static final By CONTINUE_SHOPPING = By.id("continue-shopping");
    private static final String REMOVE_BUTTON_OF =
            "//div[contains(concat(' ', normalize-space(@class), ' '), ' cart_item ')]"
                    + "[.//div[contains(@class,'inventory_item_name') and normalize-space()='%s']]"
                    + "//button[starts-with(@id,'remove')]";

    public CartPage(WebDriver driver) {
        super(driver);
    }

    /** Waits until the cart list is visible. */
    public CartPage waitUntilLoaded() {
        visible(CART_LIST);
        return this;
    }

    /** Returns every row of the cart (product name + price); an empty list when the cart is empty. */
    public List<CartLine> lines() {
        if (!isPresent(CART_ITEM)) {
            return List.of();
        }
        return allVisible(CART_ITEM).stream()
                .map(item -> new CartLine(item.findElement(ITEM_NAME).getText().trim(),
                        item.findElement(ITEM_PRICE).getText().trim()))
                .toList();
    }

    /** Returns the quantity shown on every row, e.g. ["1", "1"]. */
    public List<String> quantities() {
        if (!isPresent(QUANTITY)) {
            return List.of();
        }
        return texts(QUANTITY);
    }

    /** Clicks "Remove" on the row of the given product. */
    public void remove(String productName) {
        click(By.xpath(REMOVE_BUTTON_OF.formatted(productName)));
    }

    /** Clicks "Continue Shopping" to go back to the catalogue. */
    public void continueShopping() {
        click(CONTINUE_SHOPPING);
    }

    /** Clicks "Checkout" to start the payment flow. */
    public void checkout() {
        click(CHECKOUT);
    }

    /** True when the browser address is the cart page. */
    public boolean isCurrentPage() {
        return currentUrl().contains("/cart.html");
    }

    /** One row of the cart as the customer sees it. */
    public record CartLine(String product, String price) {
    }
}
