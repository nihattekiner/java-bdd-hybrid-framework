# `ui/driver` — the browser

**Key idea:** Selenium controls a browser through an object called a **WebDriver**. Whoever holds the WebDriver can click, type and read the page.

## `BrowserType.java`

| Member | What it does |
|---|---|
| `CHROME`, `FIREFOX`, `EDGE` | The supported browsers. |
| `from(text)` | Turns `"firefox"` (any case, from the config) into `BrowserType.FIREFOX`; unknown names fail with the list of valid ones. |

## `DriverFactory.java` — creates a browser

| Method | What it does |
|---|---|
| `create()` | Reads browser / headless / remote from the config and returns a ready-to-use WebDriver. |
| `optionsFor(browser, headless)` *(private)* | Picks the right options class for the browser. |
| `chromeOptions(...)`, `edgeOptions(...)`, `firefoxOptions(...)` *(private)* | Browser settings: headless mode, window size, and turning off the password-manager pop-ups that would cover the page after signing in to saucedemo. |
| `createLocal(...)` *(private)* | Starts the browser on this computer. Selenium Manager downloads the matching driver (chromedriver, geckodriver, msedgedriver) automatically. |
| `createRemote(...)` *(private)* | Starts the browser on a Selenium Grid at `grid.url` (see `docker-compose.yml`). |
| `configure(driver)` *(private)* | Sets the page-load timeout and window size; keeps implicit wait at 0 (only explicit waits are used). |

## `DriverManager.java` — one browser per thread

Scenarios run in parallel on several threads. A `ThreadLocal` is like a locker with one compartment per thread: each thread only sees its own browser.

| Method | What it does |
|---|---|
| `startDriver()` | Creates a browser for the current thread (called by `UiHooks` before a `@ui` scenario). |
| `getDriver()` | Returns the current thread's browser; fails with a clear message if none was started (e.g. a step used in a scenario without `@ui`). |
| `hasDriver()` | `true` if the current thread has a browser. |
| `quitDriver()` | Closes the browser and **always** empties the locker, even if closing fails, so a reused thread never finds a dead browser. |
