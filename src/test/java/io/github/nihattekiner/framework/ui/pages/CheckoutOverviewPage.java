package io.github.nihattekiner.framework.ui.pages;

import java.math.BigDecimal;
import java.util.List;

import io.github.nihattekiner.framework.support.Money;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Step 2 of checkout, "Checkout: Overview" ({@code /checkout-step-two.html}).
 *
 * <p>Shows the products being bought, the item total, the tax and the final total, with "Finish" and
 * "Cancel" buttons.
 */
public class CheckoutOverviewPage extends BasePage {

    private static final By PRODUCT_NAMES = By.className("inventory_item_name");
    private static final By ITEM_TOTAL = By.className("summary_subtotal_label");
    private static final By TAX = By.className("summary_tax_label");
    private static final By TOTAL = By.className("summary_total_label");
    private static final By FINISH = By.id("finish");
    private static final By CANCEL = By.id("cancel");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    /** Waits until the total line is visible. */
    public CheckoutOverviewPage waitUntilLoaded() {
        visible(TOTAL);
        return this;
    }

    /** Names of the products listed in the order summary. */
    public List<String> productNames() {
        return texts(PRODUCT_NAMES);
    }

    /** "Item total" amount (sum of product prices, before tax). */
    public BigDecimal itemTotal() {
        return Money.parse(text(ITEM_TOTAL));
    }

    /** "Tax" amount. */
    public BigDecimal tax() {
        return Money.parse(text(TAX));
    }

    /** "Total" amount (item total + tax). */
    public BigDecimal total() {
        return Money.parse(text(TOTAL));
    }

    /** Clicks "Finish" to place the order. */
    public void finish() {
        click(FINISH);
    }

    /** Clicks "Cancel" (returns to the catalogue). */
    public void cancel() {
        click(CANCEL);
    }
}
