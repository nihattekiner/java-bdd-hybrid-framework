# Architecture Decision Records

Short records of the decisions that shape this framework: the context, the choice, and what it costs.
Format: *Context → Decision → Consequences*. Status of every record: **Accepted**.

---

## ADR-001 · One Cucumber runner on TestNG

**Context.** UI and API scenarios share hooks, reporting and CI. Cucumber offers JUnit 5 (Platform) and TestNG runners.

**Decision.** A single `TestRunner` extends `AbstractTestNGCucumberTests`. Scenarios are selected by tags (`@ui`, `@api`, `@smoke`, `@regression`, `@known-bug`), never by separate runner classes.

**Consequences.**
- One command runs everything; `-Dcucumber.filter.tags` selects any subset.
- TestNG's `@DataProvider(parallel = true)` gives scenario-level parallelism with a single Surefire property (`dataproviderthreadcount`).
- Mirrors the TestNG-based enterprise stack this repository showcases. JUnit 5 would work equally well; the trade-off is familiarity, not capability.

## ADR-002 · PicoContainer for dependency injection

**Context.** Step classes must share per-scenario state (current page, last HTTP response, created booking id) without static fields, which would break under parallel execution.

**Decision.** `cucumber-picocontainer`. Step classes declare what they need in their constructor (`UiContext`, `ApiContext`, services); Pico creates one instance of each per scenario.

**Consequences.**
- Zero configuration and zero annotations: constructor injection only.
- State is scenario-scoped by design, so parallel scenarios cannot leak into each other.
- **vs Spring:** Spring (`cucumber-spring`) is the better choice when tests reuse an application's Spring beans or need profiles and property binding. Here there is no application context to reuse, so Spring would add startup time and configuration for no benefit.
- **vs Guice:** similar capability, but it needs modules and annotations. Pico is the smallest tool that solves the problem.

## ADR-003 · ThreadLocal `DriverManager`

**Context.** Parallel scenarios each need an isolated browser, and page objects need a driver without it being threaded through every step.

**Decision.** `DriverManager` stores the driver in a `ThreadLocal<WebDriver>`. The `@Before("@ui")` hook starts it, and `@After("@ui")` quits it and **always** calls `ThreadLocal.remove()` in a `finally` block.

**Consequences.**
- Thread-safe without synchronisation, because each scenario runs entirely on one DataProvider thread.
- `remove()` prevents leaks: TestNG reuses pooled threads, and a stale entry would otherwise point at a dead session.
- API scenarios never start a browser: the hook is tag-scoped.
- Cost: code must not hop threads within a scenario (e.g. no async step bodies). That holds for Cucumber.

## ADR-004 · Plain `By` locators, no PageFactory

**Context.** Selenium's `PageFactory` with `@FindBy` is common in tutorials.

**Decision.** Page objects keep `private static final By` locators and resolve elements through `BasePage` explicit-wait helpers when they are used.

**Consequences.**
- **No stale references:** PageFactory proxies cache elements, so saucedemo's React re-renders can throw `StaleElementReferenceException`. Resolving on use avoids that class of flakiness.
- **Waits are explicit and visible:** PageFactory's `AjaxElementLocatorFactory` hides timing behind proxies, which makes failures harder to diagnose.
- PageFactory is not part of the W3C spec, and the Selenium team discourages it for new code.
- Locators are plain values, easy to parameterise (e.g. the product card XPath built from a product name).

## ADR-005 · Explicit waits only; no `Thread.sleep`

**Decision.** The implicit wait is fixed at `0`. All synchronisation goes through `WebDriverWait` in `BasePage` (visibility, clickability, URL). The click helper retries inside the wait, ignoring `ElementClickInterceptedException` and stale references, which absorbs the sliding burger-menu animation.

**Consequences.** Implicit and explicit waits don't stack into unpredictable timeouts. Tests run as fast as the page allows, and the timeout is configurable per environment (`ui.explicit.wait.seconds`).

## ADR-006 · Selenium Manager instead of WebDriverManager

**Decision.** Drivers are resolved by Selenium Manager, which ships with Selenium 4.6+. No extra dependency, and no binaries checked into the repo.

**Consequences.** Works the same locally, on GitHub runners and in containers. Remote runs use the Grid's own drivers.

## ADR-007 · Layered configuration

**Context.** The same suite runs on a laptop, in CI and against a Docker Grid.

**Decision.** `ConfigManager` resolves every key in this order: `-D` system property → environment variable (`grid.url` → `GRID_URL`) → `config-<env>.properties` → `config.properties`.

**Consequences.**
- CI uses `-Denv=ci` for headless browsers and longer waits; any single value can still be overridden on the command line.
- Secrets would come from environment variables or CI secrets, never from committed files. The credentials in this repo are the public demo credentials published by both sites.
- Both targets have one public environment, so the env overlay currently distinguishes *where the suite runs* (`local`, `ci`). Pointing at a staging system only needs a new `config-staging.properties` file.

## ADR-008 · API layer: spec builders, services, POJOs

**Decision.**
- `SpecFactory.request()` builds the `RequestSpecification` once: base URI, JSON headers, timeouts and the recording filter. `SpecFactory.okJson()` is the `ResponseSpecification` for healthy responses (status, content type, response-time budget).
- One service class per resource (`AuthService`, `BookingService`, `HealthService`). Services return the raw `Response`, so steps can assert on non-standard status codes. Only setup helpers such as `createValid()` validate with `okJson()`.
- Lombok + Jackson POJOs for bodies. Schemas in `src/test/resources/schemas` assert the contract.
- `TokenManager` caches the auth token with a TTL behind a `synchronized` accessor.

**Consequences.** Steps read like the business language of the feature, and HTTP details live in one place. The token is fetched once instead of on every write call to a slow shared API.

## ADR-009 · HTTP logging only on failure

**Decision.** `ExchangeRecorderFilter` records every exchange into a per-thread buffer, masking `token` and `password` values. `ApiHooks` attaches the buffer to the Cucumber/Allure report and logs it **only when the scenario fails**, then clears it.

**Consequences.** Green runs stay quiet. Red runs carry the full request and response with the failure, with no rerun needed and no secrets leaked into CI logs. Logging every call (`log().all()`) would bury the useful output in parallel runs.

## ADR-010 · Known defects are failing tests, excluded by tag

**Context.** Both targets contain deliberate defects. Hiding them would be dishonest; letting them break every build would make the pipeline meaningless.

**Decision.** Each defect gets a scenario that asserts the **correct** behaviour, tagged `@known-bug` and a `@BUG-…` id, and is documented in [BUG_REPORTS.md](BUG_REPORTS.md). The runner's default expression is `not @known-bug`.

**Consequences.**
- The default pipeline stays green and trustworthy.
- `-Dcucumber.filter.tags=@known-bug` (or the manual workflow input) re-checks every defect at any time. When a scenario starts passing, the defect is fixed: drop the tag and close the report.
- The alternative of asserting the buggy behaviour would turn a regression suite into a specification of bugs.

## ADR-011 · Every scenario creates its own data

**Decision.** API scenarios create the bookings they need (`BookingDataFactory` + DataFaker). UI scenarios start from a fresh browser session. No scenario depends on another.

**Consequences.** Scenarios are parallel-safe and order-independent, and they survive restful-booker's periodic data reset. Cost: a few extra HTTP calls per scenario.

## ADR-012 · Allure 2 with history on GitHub Pages

**Decision.** `allure-cucumber7-jvm` writes results. CI generates one report per browser with the Allure 2 CLI, restores the `history` folder from the previous `gh-pages` publication, and force-pushes the result to the `gh-pages` branch with plain `git` (no third-party action, so no Node.js runtime to keep current).

**Consequences.** Trend charts and retry history work without a dedicated Allure server. Allure 3 exists, but Allure 2 has the more mature Cucumber integration and history workflow today. Migration is a CLI swap, because the results format is shared.

## ADR-013 · CI matrix runs the API once

**Decision.** The matrix runs Chrome with UI + API and Firefox with UI only (`@ui and (...)`). Pull requests run `@smoke`; pushes to `main`, the nightly schedule and manual runs run `@regression`. The manual run accepts any tag expression.

**Consequences.** Cross-browser coverage where it matters (the UI) without calling a shared public API twice per run. PR feedback stays fast.

## ADR-014 · Tests run with a fixed `en_US` JVM locale

**Context.** The first local run on a Turkish Windows machine (`tr_TR`) failed every negative API scenario with `HttpResponseException: status code: 404` instead of returning the response for assertion. Disassembling RestAssured 5.5.6 showed the cause: the response handler for 4xx/5xx is looked up under the key `Status.FAILURE.toString()`, implemented as `name().toLowerCase()` **without a locale**. On a Turkish JVM, `"FAILURE".toLowerCase()` is `"faılure"` (dotless ı), the lookup misses, and HTTPBuilder's default handler throws. Success codes are unaffected because `"SUCCESS"` contains no `I`. CI runners use an English locale, so the pipeline alone would never have exposed it.

**Decision.** Surefire starts the test JVM with `-Duser.language=en -Duser.country=US`. The framework's own code already uses `Locale.ROOT` for every case conversion.

**Consequences.** Results no longer depend on the machine's regional settings. This is the classic "Turkish I" problem, a reminder to test on the locales your users and colleagues actually have.
