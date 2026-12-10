package io.github.nihattekiner.framework.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * Step 1 of checkout, "Checkout: Your Information" ({@code /checkout-step-one.html}).
 *
 * <p>The customer types first name, last name and postal code, then clicks "Continue" or "Cancel".
 */
public class CheckoutInformationPage extends BasePage {

    private static final By FIRST_NAME = By.id("first-name");
    private static final By LAST_NAME = By.id("last-name");
    private static final By POSTAL_CODE = By.id("postal-code");
    private static final By CONTINUE = By.id("continue");
    private static final By CANCEL = By.id("cancel");
    private static final By ERROR = By.cssSelector("[data-test='error']");
    private static final By ERROR_CLOSE_BUTTON = By.cssSelector(".error-button");

    public CheckoutInformationPage(WebDriver driver) {
        super(driver);
    }

    /** Waits until the first-name field is visible. */
    public CheckoutInformationPage waitUntilLoaded() {
        visible(FIRST_NAME);
        return this;
    }

    /** Types the three fields (an empty value leaves the field empty). */
    public void enter(String firstName, String lastName, String postalCode) {
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(POSTAL_CODE, postalCode);
    }

    /** Clicks "Continue". */
    public void submit() {
        click(CONTINUE);
    }

    /** Clicks "Cancel" (returns to the cart). */
    public void cancel() {
        click(CANCEL);
    }

    /** Returns the red validation message, e.g. "Error: First Name is required". */
    public String errorMessage() {
        return text(ERROR);
    }

    /** Clicks the small "X" on the error banner. */
    public void dismissError() {
        click(ERROR_CLOSE_BUTTON);
    }

    /** True when the error banner is gone (waits up to the explicit timeout). */
    public boolean isErrorGone() {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(ERROR));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Current value of the first-name field. */
    public String firstName() {
        return value(FIRST_NAME);
    }

    /** Current value of the last-name field. */
    public String lastName() {
        return value(LAST_NAME);
    }

    /** Current value of the postal-code field. */
    public String postalCode() {
        return value(POSTAL_CODE);
    }
}
