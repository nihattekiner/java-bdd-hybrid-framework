package io.github.nihattekiner.framework.context;

import java.time.Instant;

import io.github.nihattekiner.framework.ui.components.HeaderComponent;
import io.github.nihattekiner.framework.ui.driver.DriverManager;
import io.github.nihattekiner.framework.ui.pages.CartPage;
import io.github.nihattekiner.framework.ui.pages.CheckoutCompletePage;
import io.github.nihattekiner.framework.ui.pages.CheckoutInformationPage;
import io.github.nihattekiner.framework.ui.pages.CheckoutOverviewPage;
import io.github.nihattekiner.framework.ui.pages.InventoryPage;
import io.github.nihattekiner.framework.ui.pages.LoginPage;
import io.github.nihattekiner.framework.ui.pages.ProductDetailsPage;

/**
 * Per-scenario UI state, shared between step classes by PicoContainer.
 *
 * <p>PicoContainer creates one instance per scenario and injects the same instance into every step
 * class that asks for it. Pages are created lazily, after the {@code @Before} hook has started the
 * browser for the current thread.
 */
public class UiContext {

    private LoginPage loginPage;
    private InventoryPage inventoryPage;
    private ProductDetailsPage productDetailsPage;
    private CartPage cartPage;
    private CheckoutInformationPage checkoutInformationPage;
    private CheckoutOverviewPage checkoutOverviewPage;
    private CheckoutCompletePage checkoutCompletePage;
    private HeaderComponent header;

    private Instant signInStartedAt;

    public LoginPage loginPage() {
        if (loginPage == null) {
            loginPage = new LoginPage(DriverManager.getDriver());
        }
        return loginPage;
    }

    public InventoryPage inventoryPage() {
        if (inventoryPage == null) {
            inventoryPage = new InventoryPage(DriverManager.getDriver());
        }
        return inventoryPage;
    }

    public ProductDetailsPage productDetailsPage() {
        if (productDetailsPage == null) {
            productDetailsPage = new ProductDetailsPage(DriverManager.getDriver());
        }
        return productDetailsPage;
    }

    public CartPage cartPage() {
        if (cartPage == null) {
            cartPage = new CartPage(DriverManager.getDriver());
        }
        return cartPage;
    }

    public CheckoutInformationPage checkoutInformationPage() {
        if (checkoutInformationPage == null) {
            checkoutInformationPage = new CheckoutInformationPage(DriverManager.getDriver());
        }
        return checkoutInformationPage;
    }

    public CheckoutOverviewPage checkoutOverviewPage() {
        if (checkoutOverviewPage == null) {
            checkoutOverviewPage = new CheckoutOverviewPage(DriverManager.getDriver());
        }
        return checkoutOverviewPage;
    }

    public CheckoutCompletePage checkoutCompletePage() {
        if (checkoutCompletePage == null) {
            checkoutCompletePage = new CheckoutCompletePage(DriverManager.getDriver());
        }
        return checkoutCompletePage;
    }

    public HeaderComponent header() {
        if (header == null) {
            header = new HeaderComponent(DriverManager.getDriver());
        }
        return header;
    }

    public Instant signInStartedAt() {
        return signInStartedAt;
    }

    public void markSignInStarted() {
        this.signInStartedAt = Instant.now();
    }
}
