package io.github.nihattekiner.framework.ui.driver;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import io.github.nihattekiner.framework.config.ConfigManager;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Creates fully configured {@link WebDriver} instances.
 *
 * <p>Local drivers are resolved by Selenium Manager (bundled with Selenium 4), so no
 * WebDriverManager dependency or checked-in driver binaries are needed.
 */
public final class DriverFactory {

    private static final Logger LOG = LoggerFactory.getLogger(DriverFactory.class);

    private DriverFactory() {
    }

    public static WebDriver create() {
        BrowserType browser = BrowserType.from(ConfigManager.browser());
        boolean headless = ConfigManager.headless();
        boolean remote = ConfigManager.remote();
        Capabilities options = optionsFor(browser, headless);

        LOG.info("Starting {} (headless={}, remote={})", browser, headless, remote);
        WebDriver driver = remote ? createRemote(options) : createLocal(browser, options);
        configure(driver);
        return driver;
    }

    private static Capabilities optionsFor(BrowserType browser, boolean headless) {
        int width = ConfigManager.getInt("window.width");
        int height = ConfigManager.getInt("window.height");
        return switch (browser) {
            case CHROME -> chromeOptions(headless, width, height);
            case FIREFOX -> firefoxOptions(headless, width, height);
            case EDGE -> edgeOptions(headless, width, height);
        };
    }

    private static ChromeOptions chromeOptions(boolean headless, int width, int height) {
        ChromeOptions options = new ChromeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=%d,%d".formatted(width, height), "--disable-dev-shm-usage",
                // The saucedemo password triggers Chrome's "change your password" leak dialog.
                "--disable-features=PasswordLeakDetection");
        options.setExperimentalOption("prefs", passwordManagerOff());
        return options;
    }

    private static EdgeOptions edgeOptions(boolean headless, int width, int height) {
        EdgeOptions options = new EdgeOptions();
        if (headless) {
            options.addArguments("--headless=new");
        }
        options.addArguments("--window-size=%d,%d".formatted(width, height), "--disable-dev-shm-usage",
                "--disable-features=PasswordLeakDetection");
        options.setExperimentalOption("prefs", passwordManagerOff());
        return options;
    }

    private static FirefoxOptions firefoxOptions(boolean headless, int width, int height) {
        FirefoxOptions options = new FirefoxOptions();
        if (headless) {
            options.addArguments("-headless");
        }
        options.addArguments("--width=" + width, "--height=" + height);
        options.addPreference("signon.rememberSignons", false);
        return options;
    }

    private static Map<String, Object> passwordManagerOff() {
        Map<String, Object> prefs = new HashMap<>();
        prefs.put("credentials_enable_service", false);
        prefs.put("profile.password_manager_enabled", false);
        prefs.put("profile.password_manager_leak_detection", false);
        return prefs;
    }

    private static WebDriver createLocal(BrowserType browser, Capabilities options) {
        return switch (browser) {
            case CHROME -> new ChromeDriver((ChromeOptions) options);
            case FIREFOX -> new FirefoxDriver((FirefoxOptions) options);
            case EDGE -> new EdgeDriver((EdgeOptions) options);
        };
    }

    private static WebDriver createRemote(Capabilities options) {
        String gridUrl = ConfigManager.gridUrl();
        try {
            return new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
        } catch (MalformedURLException | IllegalArgumentException e) {
            throw new IllegalStateException("Invalid Selenium Grid URL: " + gridUrl, e);
        }
    }

    private static void configure(WebDriver driver) {
        // Implicit wait stays at 0: mixing implicit and explicit waits causes unpredictable timeouts.
        driver.manage().timeouts().implicitlyWait(Duration.ZERO);
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(ConfigManager.pageLoadTimeoutSeconds()));
        driver.manage().window().setSize(new Dimension(ConfigManager.getInt("window.width"),
                ConfigManager.getInt("window.height")));
    }
}
