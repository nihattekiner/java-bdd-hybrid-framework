package io.github.nihattekiner.framework.ui.pages;

import io.github.nihattekiner.framework.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME = By.id("user-name");
    private static final By PASSWORD = By.id("password");
    private static final By LOGIN_BUTTON = By.id("login-button");
    private static final By ERROR = By.cssSelector("[data-test='error']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(ConfigManager.uiBaseUrl());
        visible(USERNAME);
        return this;
    }

    public void signIn(String username, String password) {
        type(USERNAME, username);
        type(PASSWORD, password);
        click(LOGIN_BUTTON);
    }

    public String errorMessage() {
        return text(ERROR);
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
