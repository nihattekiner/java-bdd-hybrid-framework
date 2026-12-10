/**
 * <b>Driver: starting, sharing and closing the browser.</b>
 *
 * <p>Selenium controls a browser through a "WebDriver". {@code DriverFactory} creates one (Chrome, Firefox or
 * Edge; visible or headless; on this computer or on a Selenium Grid). {@code DriverManager} keeps one browser
 * per thread, so scenarios running at the same time each get their own window. {@code BrowserType} is the list
 * of supported browsers.
 *
 * <p>A detailed, method-by-method guide is in the {@code README.md} file of this folder.
 */
package io.github.nihattekiner.framework.ui.driver;
