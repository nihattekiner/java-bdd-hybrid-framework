package io.github.nihattekiner.framework.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.Optional;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Layered, read-only configuration.
 *
 * <p>Resolution order for every key (first match wins):
 * <ol>
 *     <li>JVM system property, e.g. {@code -Dbrowser=firefox}</li>
 *     <li>Environment variable, upper snake case, e.g. {@code BROWSER} or {@code GRID_URL} for {@code grid.url}</li>
 *     <li>{@code config/config-<env>.properties}, where env comes from {@code -Denv} / {@code ENV} (default {@code local})</li>
 *     <li>{@code config/config.properties}</li>
 * </ol>
 */
public final class ConfigManager {

    private static final Logger LOG = LoggerFactory.getLogger(ConfigManager.class);
    private static final String BASE_FILE = "config/config.properties";
    private static final String ENV_FILE_PATTERN = "config/config-%s.properties";

    private static final String ENVIRONMENT = lookupRaw("env").orElse("local");
    private static final Properties PROPERTIES = loadProperties();

    private ConfigManager() {
    }

    // ---------------------------------------------------------------- generic accessors

    public static String get(String key) {
        return find(key).orElseThrow(() -> new IllegalStateException("Missing configuration key: " + key));
    }

    public static Optional<String> find(String key) {
        return lookupRaw(key).or(() -> Optional.ofNullable(PROPERTIES.getProperty(key)))
                .map(String::trim)
                .filter(value -> !value.isEmpty());
    }

    public static int getInt(String key) {
        String value = get(key);
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Configuration key '%s' must be an integer but was '%s'".formatted(key, value), e);
        }
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static String environment() {
        return ENVIRONMENT;
    }

    // ---------------------------------------------------------------- typed shortcuts

    public static String browser() {
        return get("browser").toLowerCase(Locale.ROOT);
    }

    public static boolean headless() {
        return getBoolean("headless");
    }

    public static boolean remote() {
        return getBoolean("remote");
    }

    public static String gridUrl() {
        return get("grid.url");
    }

    public static String uiBaseUrl() {
        return get("ui.base.url");
    }

    public static String uiPassword() {
        return get("ui.password");
    }

    public static int explicitWaitSeconds() {
        return getInt("ui.explicit.wait.seconds");
    }

    public static int pageLoadTimeoutSeconds() {
        return getInt("ui.page.load.timeout.seconds");
    }

    public static String apiBaseUrl() {
        return get("api.base.url");
    }

    // ---------------------------------------------------------------- internals

    private static Optional<String> lookupRaw(String key) {
        String fromSystem = System.getProperty(key);
        if (fromSystem != null && !fromSystem.isBlank()) {
            return Optional.of(fromSystem);
        }
        String envName = key.toUpperCase(Locale.ROOT).replace('.', '_').replace('-', '_');
        return Optional.ofNullable(System.getenv(envName)).filter(value -> !value.isBlank());
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        loadInto(properties, BASE_FILE, true);
        loadInto(properties, ENV_FILE_PATTERN.formatted(ENVIRONMENT), false);
        LOG.info("Configuration loaded for environment '{}'", ENVIRONMENT);
        return properties;
    }

    private static void loadInto(Properties target, String resource, boolean required) {
        try (InputStream stream = ConfigManager.class.getClassLoader().getResourceAsStream(resource)) {
            if (stream == null) {
                if (required) {
                    throw new IllegalStateException("Required configuration file not found on classpath: " + resource);
                }
                LOG.warn("Optional configuration file not found: {}", resource);
                return;
            }
            Properties layer = new Properties();
            layer.load(stream);
            target.putAll(layer);
        } catch (IOException e) {
            throw new IllegalStateException("Could not read configuration file: " + resource, e);
        }
    }
}
