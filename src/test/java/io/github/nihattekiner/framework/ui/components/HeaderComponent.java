package io.github.nihattekiner.framework.ui.components;

import io.github.nihattekiner.framework.ui.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Header shared by every authenticated page: cart icon, badge and burger menu. */
public class HeaderComponent extends BasePage {

    private static final By CART_LINK = By.className("shopping_cart_link");
    private static final By CART_BADGE = By.className("shopping_cart_badge");
    private static final By MENU_BUTTON = By.id("react-burger-menu-btn");
    private static final By CLOSE_MENU_BUTTON = By.id("react-burger-cross-btn");
    private static final By LOGOUT_LINK = By.id("logout_sidebar_link");
    private static final By RESET_LINK = By.id("reset_sidebar_link");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    /** Returns the number on the cart badge, or 0 when no badge is rendered. */
    public int cartBadgeCount() {
        if (!isVisible(CART_BADGE)) {
            return 0;
        }
        return Integer.parseInt(text(CART_BADGE));
    }

    public boolean isCartBadgeVisible() {
        return isVisible(CART_BADGE);
    }

    public void openCart() {
        click(CART_LINK);
    }

    public void logout() {
        click(MENU_BUTTON);
        click(LOGOUT_LINK);
    }

    public void resetAppState() {
        click(MENU_BUTTON);
        click(RESET_LINK);
        click(CLOSE_MENU_BUTTON);
    }
}
