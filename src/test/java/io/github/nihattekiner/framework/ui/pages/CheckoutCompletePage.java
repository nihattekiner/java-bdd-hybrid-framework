package io.github.nihattekiner.framework.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * The order confirmation page, "Checkout: Complete!" ({@code /checkout-complete.html}).
 */
public class CheckoutCompletePage extends BasePage {

    private static final By HEADER = By.className("complete-header");
    private static final By BACK_HOME = By.id("back-to-products");

    public CheckoutCompletePage(WebDriver driver) {
        super(driver);
    }

    /** Returns the big confirmation text, e.g. "Thank you for your order!". */
    public String confirmationMessage() {
        return text(HEADER);
    }

    /** Clicks "Back Home" to return to the catalogue. */
    public void backHome() {
        click(BACK_HOME);
    }
}
