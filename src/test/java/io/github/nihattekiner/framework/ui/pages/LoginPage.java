package io.github.nihattekiner.framework.ui.pages;

import io.github.nihattekiner.framework.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/**
 * The Swag Labs sign-in page (https://www.saucedemo.com).
 *
 * <p>Knows where the username field, password field, login button and error message are, and offers
 * actions a person would do there: open the page, sign in, read or close the error.
 */
public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("user-name");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");
    private static final By ERROR = By.cssSelector("[data-test='error']");
    private static final By ERROR_CLOSE_BUTTON = By.cssSelector(".error-button");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    /** Opens the sign-in page and waits until the username field is visible. */
    public LoginPage open() {
        driver.get(ConfigManager.uiBaseUrl());
        visible(USERNAME);
        return this;
    }

    /** Opens any site path (e.g. {@code /cart.html}) directly, without signing in first. */
    public void openPath(String path) {
        driver.get(ConfigManager.uiBaseUrl() + path);
    }

    /** Types the username and password, then clicks the Login button. */
    public void signIn(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
    }

    /** Types the username and password, then presses Enter in the password field instead of clicking. */
    public void signInWithEnterKey(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        visible(PASSWORD).sendKeys(Keys.ENTER);
    }

    /** Returns the red error text shown under the form. */
    public String errorMessage() {
        return text(ERROR);
    }

    /** Clicks the small "X" on the error banner. */
    public void dismissError() {
        click(ERROR_CLOSE_BUTTON);
    }

    /** True when the error banner is gone (waits up to the explicit timeout for it to disappear). */
    public boolean isErrorGone() {
        try {
            return wait.until(ExpectedConditions.invisibilityOfElementLocated(ERROR));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Returns the HTML {@code type} attribute of the password field ("password" means the text is masked). */
    public String passwordFieldType() {
        return visible(PASSWORD).getDomAttribute("type");
    }

    /** Waits up to the explicit timeout for the login form, e.g. after a logout redirect. */
    public boolean isDisplayed() {
        try {
            visible(LOGIN_BUTTON);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }
}
