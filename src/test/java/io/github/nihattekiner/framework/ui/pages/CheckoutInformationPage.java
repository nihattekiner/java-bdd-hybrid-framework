package io.github.nihattekiner.framework.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckoutInformationPage extends BasePage {

    private static final By FIRST_NAME = By.id("first-name");
    private static final By LAST_NAME = By.id("last-name");
    private static final By POSTAL_CODE = By.id("postal-code");
    private static final By CONTINUE = By.id("continue");
    private static final By ERROR = By.cssSelector("[data-test='error']");

    public CheckoutInformationPage(WebDriver driver) {
        super(driver);
    }

    public CheckoutInformationPage waitUntilLoaded() {
        visible(FIRST_NAME);
        return this;
    }

    public void enter(String firstName, String lastName, String postalCode) {
        type(FIRST_NAME, firstName);
        type(LAST_NAME, lastName);
        type(POSTAL_CODE, postalCode);
    }

    public void submit() {
        click(CONTINUE);
    }

    public String errorMessage() {
        return text(ERROR);
    }

    public String firstName() {
        return value(FIRST_NAME);
    }

    public String lastName() {
        return value(LAST_NAME);
    }

    public String postalCode() {
        return value(POSTAL_CODE);
    }
}
