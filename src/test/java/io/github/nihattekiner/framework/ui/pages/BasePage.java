package io.github.nihattekiner.framework.ui.pages;

import java.time.Duration;
import java.util.List;

import io.github.nihattekiner.framework.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Base class for all page objects.
 *
 * <p>Pages keep plain {@link By} locators and resolve elements lazily through explicit waits. No
 * element is cached, so React re-renders on saucedemo never produce stale references, and no
 * {@code Thread.sleep} is needed anywhere.
 */
public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigManager.explicitWaitSeconds()));
        this.wait.ignoring(StaleElementReferenceException.class)
                .ignoring(ElementClickInterceptedException.class);
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected List<WebElement> allVisible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfAllElementsLocatedBy(locator));
    }

    /**
     * Waits for the element to be clickable, then clicks. The click is retried inside the wait,
     * which absorbs short-lived overlays such as the sliding burger menu.
     */
    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator));
        wait.until(d -> {
            d.findElement(locator).click();
            return true;
        });
    }

    protected void type(By locator, String text) {
        WebElement element = visible(locator);
        element.clear();
        if (text != null && !text.isEmpty()) {
            element.sendKeys(text);
        }
    }

    protected String text(By locator) {
        return visible(locator).getText().trim();
    }

    /**
     * Waits up to the explicit timeout for the element to show the expected text, then returns
     * whatever it shows. Use it where the page re-renders after a click or navigation: an
     * immediate read could catch the text from before the re-render.
     */
    protected String textOnceItReads(By locator, String expected) {
        try {
            wait.until(ExpectedConditions.textToBe(locator, expected));
        } catch (TimeoutException e) {
            // Fall through: the caller's assertion reports the text that is actually shown.
        }
        return text(locator);
    }

    protected List<String> texts(By locator) {
        return allVisible(locator).stream().map(element -> element.getText().trim()).toList();
    }

    protected String value(By locator) {
        String value = visible(locator).getDomProperty("value");
        return value == null ? "" : value;
    }

    protected boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    protected boolean isVisible(By locator) {
        List<WebElement> elements = driver.findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    protected void waitForUrlContaining(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    /** Returns the address currently shown in the browser. */
    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    /** Reloads the current page, like pressing F5. */
    public void refreshPage() {
        driver.navigate().refresh();
    }

    /** Goes one page back in the browser history, like the browser's Back button. */
    public void goBackInBrowser() {
        driver.navigate().back();
    }
}
