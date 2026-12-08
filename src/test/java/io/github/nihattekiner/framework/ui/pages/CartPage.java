package io.github.nihattekiner.framework.ui.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {

    private static final By CART_LIST = By.className("cart_list");
    private static final By CART_ITEM = By.className("cart_item");
    private static final By ITEM_NAME = By.className("inventory_item_name");
    private static final By ITEM_PRICE = By.className("inventory_item_price");
    private static final By CHECKOUT = By.id("checkout");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public CartPage waitUntilLoaded() {
        visible(CART_LIST);
        return this;
    }

    public List<CartLine> lines() {
        if (!isPresent(CART_ITEM)) {
            return List.of();
        }
        return allVisible(CART_ITEM).stream()
                .map(item -> new CartLine(item.findElement(ITEM_NAME).getText().trim(),
                        item.findElement(ITEM_PRICE).getText().trim()))
                .toList();
    }

    public void checkout() {
        click(CHECKOUT);
    }

    /** One row of the cart as the customer sees it. */
    public record CartLine(String product, String price) {
    }
}
