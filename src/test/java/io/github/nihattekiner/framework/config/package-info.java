/**
 * <b>Config: where every setting comes from.</b>
 *
 * <p>Settings such as the browser, headless mode, website address or API address are not hard-coded in the
 * tests. {@code ConfigManager} reads them from {@code src/test/resources/config/*.properties} and lets you
 * override any of them from the command line ({@code -Dbrowser=firefox}) or with an environment variable
 * ({@code BROWSER=firefox}).
 *
 * <p>A detailed, method-by-method guide is in the {@code README.md} file of this folder.
 */
package io.github.nihattekiner.framework.config;
