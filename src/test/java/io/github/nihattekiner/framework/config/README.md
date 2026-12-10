# `config` — where settings come from

**In one sentence:** `ConfigManager` answers questions like "which browser?", "headless or not?" and "what is the website address?" so that no test has these values written inside it.

## How a value is found (first match wins)

1. A `-D` option on the command line: `mvn test -Dbrowser=firefox`
2. An environment variable in upper case with `_` instead of `.`: `BROWSER=firefox`, `GRID_URL=...`
3. `src/test/resources/config/config-<env>.properties`, where `<env>` comes from `-Denv=ci` (default `local`)
4. `src/test/resources/config/config.properties`

## `ConfigManager.java` methods

| Method | What it does | Example |
|---|---|---|
| `get(key)` | Returns the value of a setting; fails with a clear message if it does not exist. | `ConfigManager.get("api.username")` → `"admin"` |
| `find(key)` | Same as `get`, but returns an empty `Optional` instead of failing. | `find("grid.url").orElse("...")` |
| `getInt(key)` | Returns the value as a whole number. | `getInt("window.width")` → `1920` |
| `getBoolean(key)` | Returns `true` or `false`. | `getBoolean("headless")` |
| `environment()` | Which environment file was loaded (`local`, `ci`, ...). | |
| `browser()` | Browser name in lower case: `chrome`, `firefox` or `edge`. | |
| `headless()` | `true` = the browser runs invisibly (no window). | |
| `remote()` | `true` = use a Selenium Grid instead of a local browser. | |
| `gridUrl()` | Address of the Selenium Grid, e.g. `http://localhost:4444`. | |
| `uiBaseUrl()` | Website under test: `https://www.saucedemo.com`. | |
| `uiPassword()` | The shared demo password `secret_sauce`. | |
| `explicitWaitSeconds()` | How long to wait for an element before failing. | |
| `pageLoadTimeoutSeconds()` | How long a page may take to load. | |
| `apiBaseUrl()` | API under test: `https://restful-booker.herokuapp.com`. | |
| `lookupRaw(key)` *(private)* | Checks `-D` options, then environment variables. | |
| `loadProperties()` / `loadInto(...)` *(private)* | Reads the `.properties` files once when the class is first used. | |

Why `Locale.ROOT` is used for `toLowerCase` / `toUpperCase`: on a Turkish computer `"I".toLowerCase()` would give `"ı"`, breaking names such as `FIREFOX`. See ADR-014 in `docs/DECISIONS.md`.
