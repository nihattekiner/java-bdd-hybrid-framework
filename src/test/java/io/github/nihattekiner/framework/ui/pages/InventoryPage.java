package io.github.nihattekiner.framework.ui.pages;

import java.math.BigDecimal;
import java.util.List;

import io.github.nihattekiner.framework.config.ConfigManager;
import io.github.nihattekiner.framework.support.Money;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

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

    public InventoryPage openDirectly() {
        driver.get(ConfigManager.uiBaseUrl() + "/inventory.html");
        return this;
    }

    public InventoryPage waitUntilLoaded() {
        visible(INVENTORY_LIST);
        return this;
    }

    public boolean isDisplayed() {
        return isVisible(INVENTORY_LIST);
    }

    public void sortBy(String visibleOption) {
        new Select(visible(SORT_DROPDOWN)).selectByVisibleText(visibleOption);
    }

    public List<String> productNames() {
        return texts(ITEM_NAMES);
    }

    public List<BigDecimal> productPrices() {
        return texts(ITEM_PRICES).stream().map(Money::parse).toList();
    }

    public List<String> productImageSources() {
        return allVisible(ITEM_IMAGES).stream().map(image -> image.getDomAttribute("src")).toList();
    }

    public String priceOf(String productName) {
        WebElement card = visible(By.xpath(ITEM_CARD.formatted(productName)));
        return card.findElement(ITEM_PRICES).getText().trim();
    }

    public void addToCart(String productName) {
        click(By.xpath(ITEM_CARD.formatted(productName) + "//button[starts-with(@id,'add-to-cart')]"));
    }

    public void removeFromCart(String productName) {
        click(By.xpath(ITEM_CARD.formatted(productName) + "//button[starts-with(@id,'remove')]"));
    }
}
