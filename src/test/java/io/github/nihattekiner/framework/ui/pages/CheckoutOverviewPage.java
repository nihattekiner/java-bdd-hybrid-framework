package io.github.nihattekiner.framework.ui.pages;

import java.math.BigDecimal;

import io.github.nihattekiner.framework.support.Money;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutOverviewPage extends BasePage {

    private static final By ITEM_TOTAL = By.className("summary_subtotal_label");
    private static final By TAX = By.className("summary_tax_label");
    private static final By TOTAL = By.className("summary_total_label");
    private static final By FINISH = By.id("finish");

    public CheckoutOverviewPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutOverviewPage waitUntilLoaded() {
        visible(TOTAL);
        return this;
    }

    public BigDecimal itemTotal() {
        return Money.parse(text(ITEM_TOTAL));
    }

    public BigDecimal tax() {
        return Money.parse(text(TAX));
    }

    public BigDecimal total() {
        return Money.parse(text(TOTAL));
    }

    public void finish() {
        click(FINISH);
    }
}
