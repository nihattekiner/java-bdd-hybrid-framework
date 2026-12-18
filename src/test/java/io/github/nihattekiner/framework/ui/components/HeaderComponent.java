package io.github.nihattekiner.framework.ui.components;

import io.github.nihattekiner.framework.ui.pages.BasePage;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * The header bar visible on every page after sign-in: the cart icon with its badge and the burger menu
 * (All Items, About, Logout, Reset App State).
 *
 * <p>It is a "component" rather than a page because it is not a page of its own: it appears on top of
 * every page, so every step class can use it.
 */
public class HeaderComponent extends BasePage {

    private static final By CART_LINK = By.className("shopping_cart_link");
    private static final By CART_BADGE = By.className("shopping_cart_badge");
    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By CLOSE_MENU_BUTTON = By.id("react-burger-cross-btn");
    private static final By ALL_ITEMS_LINK = By.id("inventory_sidebar_link");
    private static final By ABOUT_LINK = By.id("about_sidebar_link");
    private static final By LOGOUT_LINK = By.id("logout_sidebar_link");
    private static final By RESET_LINK = By.id("reset_sidebar_link");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    /** Returns the number on the cart badge, or 0 when no badge is shown. */
    public int cartBadgeCount() {
        if (!isVisible(CART_BADGE)) {
            return 0;
        }
        return Integer.parseInt(text(CART_BADGE));
    }

    /** True when the small red number is shown on the cart icon. */
    public boolean isCartBadgeVisible() {
        return isVisible(CART_BADGE);
    }

    /** Clicks the cart icon. */
    public void openCart() {
        click(CART_LINK);
    }

    /** Opens the burger menu and clicks "Logout". */
    public void logout() {
        openMenu();
        click(LOGOUT_LINK);
    }

    /** Opens the burger menu, clicks "Reset App State" and closes the menu. */
    public void resetAppState() {
        openMenu();
        click(RESET_LINK);
        click(CLOSE_MENU_BUTTON);
    }

    /** Opens the burger menu and clicks "All Items" (back to the catalogue). */
    public void openAllItems() {
        openMenu();
        click(ALL_ITEMS_LINK);
    }

    /** Opens the burger menu and returns where the "About" link points, without leaving the site. */
    public String aboutLinkTarget() {
        openMenu();
        return visible(ABOUT_LINK).getDomAttribute("href");
    }

    /**
     * Clicks the burger button until the side menu is open (at most three times). Right after a
     * page loads, the first click can land before the page has wired up the button and do nothing.
     */
    private void openMenu() {
        WebDriverWait menuWait = new WebDriverWait(driver, Duration.ofSeconds(3));
        for (int attempt = 1; ; attempt++) {
            click(MENU_BUTTON);
            try {
                menuWait.until(ExpectedConditions.visibilityOfElementLocated(LOGOUT_LINK));
                return;
            } catch (TimeoutException e) {
                if (attempt == 3) {
                    throw e;
                }
            }
        }
    }
}
