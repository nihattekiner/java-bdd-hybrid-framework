package io.github.nihattekiner.framework.ui.driver;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Holds one {@link WebDriver} per thread.
 *
 * <p>Scenarios run in parallel on TestNG DataProvider threads. A {@link ThreadLocal} gives every
 * scenario its own isolated browser without passing the driver through every constructor, and
 * {@link #quitDriver()} always removes the entry so pooled threads never leak a dead session.
 */
public final class DriverManager {

    private static final Logger LOG = LoggerFactory.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    public static void startDriver() {
        if (DRIVER.get() != null) {
            LOG.warn("A driver is already running on this thread; reusing it");
            return;
        }
        DRIVER.set(DriverFactory.create());
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "No WebDriver on thread '%s'. Is the scenario tagged @ui?".formatted(Thread.currentThread().getName()));
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
        } catch (WebDriverException e) {
            // The session may already be gone (crashed browser, Grid timeout). Teardown must not fail the run.
            LOG.warn("Ignoring error while quitting driver: {}", e.getMessage());
        } finally {
            DRIVER.remove();
        }
    }
}
