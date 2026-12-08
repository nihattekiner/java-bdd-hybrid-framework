package io.github.nihattekiner.framework.hooks;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.github.nihattekiner.framework.ui.driver.DriverManager;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Browser lifecycle for scenarios tagged {@code @ui}. */
public class UiHooks {

    private static final Logger LOG = LoggerFactory.getLogger(UiHooks.class);

    @Before("@ui")
    public void startBrowser(Scenario scenario) {
        LOG.info("Starting browser for scenario '{}'", scenario.getName());
        DriverManager.startDriver();
    }

    /**
     * Attaches evidence on failure, then always quits the browser.
     *
     * <p>{@code scenario.attach} feeds both the Cucumber HTML report and Allure: the Allure Cucumber
     * plugin listens to the same attachment events, so nothing is attached twice.
     */
    @After("@ui")
    public void captureEvidenceAndQuit(Scenario scenario) {
        try {
            if (scenario.isFailed() && DriverManager.hasDriver()) {
                WebDriver driver = DriverManager.getDriver();
                byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", "Screenshot on failure");
                scenario.attach(driver.getCurrentUrl(), "text/plain", "URL on failure");
            }
        } catch (RuntimeException e) {
            // Evidence is best effort; a failing screenshot must never hide the real failure.
            LOG.warn("Could not capture failure evidence: {}", e.getMessage());
        } finally {
            DriverManager.quitDriver();
        }
    }
}
