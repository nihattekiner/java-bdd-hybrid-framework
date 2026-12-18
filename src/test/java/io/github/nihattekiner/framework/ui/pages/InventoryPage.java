package io.github.nihattekiner.framework.ui.pages;

import java.math.BigDecimal;
import java.util.List;

import io.github.nihattekiner.framework.config.ConfigManager;
import io.github.nihattekiner.framework.support.Money;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

/**
 * The product catalogue ("Products" page, {@code /inventory.html}) shown after signing in.
 *
 * <p>Reads product names, prices and images, changes the sort order, and adds or removes products from
 * the cart. A product is always found by its visible name, exactly as a customer would find it.
 */
public class InventoryPage extends BasePage {

    private static final By INVENTORY_LIST = By.className("inventory_list");
    private static final By ITEM_NAMES = By.className("inventory_item_name");
    private static final By ITEM_PRICES = By.className("inventory_item_price");
    private static final By ITEM_IMAGES = By.cssSelector(".inventory_item_img img");
    private static final By SORT_DROPDOWN = By.className("product_sort_container");

    /** Card of a single product, located by its visible name. */
    private static final String ITEM_CARD =
            "//div[contains(@class,'inventory_item_description')]"
                    + "[.//div[contains(@class,'inventory_item_name') and normalize-space()='%s']]";

    public InventoryPage(WebDriver driver) {
        super(driver);
    }

    /** Opens {@code /inventory.html} directly by URL. */
    public InventoryPage openDirectly() {
        driver.get(ConfigManager.uiBaseUrl() + "/inventory.html");
        return this;
    }

    /** Waits until the product list is visible. */
    public InventoryPage waitUntilLoaded() {
        visible(INVENTORY_LIST);
        return this;
    }

    /** True when the product list is visible right now. */
    public boolean isDisplayed() {
        return isVisible(INVENTORY_LIST);
    }

    /** Picks an option in the sort dropdown by its visible text, e.g. "Price (low to high)". */
    public void sortBy(String visibleOption) {
        new Select(visible(SORT_DROPDOWN)).selectByVisibleText(visibleOption);
    }

    /** Returns the text of the option currently selected in the sort dropdown. */
    public String selectedSortOption() {
        return new Select(visible(SORT_DROPDOWN)).getFirstSelectedOption().getText().trim();
    }

    /** Returns all product names in the order they are displayed. */
    public List<String> productNames() {
        return texts(ITEM_NAMES);
    }

    /** Returns all product prices, in display order, as numbers. */
    public List<BigDecimal> productPrices() {
        return texts(ITEM_PRICES).stream().map(Money::parse).toList();
    }

    /** Returns the image address ({@code src}) of every product. */
    public List<String> productImageSources() {
        return allVisible(ITEM_IMAGES).stream().map(image -> image.getDomAttribute("src")).toList();
    }

    /** Returns the price label of one product, e.g. "$29.99". */
    public String priceOf(String productName) {
        WebElement card = visible(By.xpath(ITEM_CARD.formatted(productName)));
        return card.findElement(ITEM_PRICES).getText().trim();
    }

    /** Returns the text on the product's button: "Add to cart" or "Remove". */
    public String buttonTextOf(String productName) {
        return text(By.xpath(ITEM_CARD.formatted(productName) + "//button"));
    }

    /**
     * Returns the button text of one product, after giving it time to change to {@code expected}.
     * After going back from the details page the catalogue re-renders, and an immediate read
     * can still see the old button.
     */
    public String buttonTextOf(String productName, String expected) {
        return textOnceItReads(By.xpath(ITEM_CARD.formatted(productName) + "//button"), expected);
    }

    /** Clicks "Add to cart" for one product. */
    public void addToCart(String productName) {
        click(By.xpath(ITEM_CARD.formatted(productName) + "//button[starts-with(@id,'add-to-cart')]"));
    }

    /** Clicks "Remove" for one product. */
    public void removeFromCart(String productName) {
        click(By.xpath(ITEM_CARD.formatted(productName) + "//button[starts-with(@id,'remove')]"));
    }

    /** Clicks the product name to open its details page. */
    public void openProduct(String productName) {
        click(By.xpath(ITEM_CARD.formatted(productName) + "//div[contains(@class,'inventory_item_name')]"));
    }
}
