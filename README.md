# java-bdd-hybrid-framework

**A production-style BDD test automation framework: Selenium UI and RestAssured API tests in one Cucumber suite, run in parallel, reported with Allure, and executed on every push by GitHub Actions.**

[![CI](https://github.com/nihattekiner/java-bdd-hybrid-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/nihattekiner/java-bdd-hybrid-framework/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Selenium](https://img.shields.io/badge/Selenium-4.46-43B02A?logo=selenium)
![Cucumber](https://img.shields.io/badge/Cucumber-7.34-23D96C?logo=cucumber)
[![Allure Report](https://img.shields.io/badge/Allure-live%20report-ff6c37)](https://nihattekiner.github.io/java-bdd-hybrid-framework/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

| | |
|---|---|
| **UI under test** | [Swag Labs / saucedemo.com](https://www.saucedemo.com): sign-in, catalogue, cart, checkout |
| **API under test** | [restful-booker](https://restful-booker.herokuapp.com/apidoc/index.html): auth and booking CRUD |
| **Scenarios** | 33 scenarios, 49 executions (Scenario Outline examples included) |
| **Defects documented** | 12, each reproducible by a tagged scenario → [BUG_REPORTS.md](docs/BUG_REPORTS.md) |

---

## Architecture

```mermaid
flowchart LR
    subgraph Specs["Gherkin specs (business language)"]
        UIF["features/ui/*.feature"]
        APIF["features/api/*.feature"]
    end

    Runner["TestRunner<br/>Cucumber + TestNG<br/>@DataProvider(parallel=true)"]
    Pico["PicoContainer<br/>UiContext · ApiContext<br/>(one per scenario)"]

    subgraph UI["UI layer"]
        UISteps["UI step definitions"]
        Pages["Page Objects<br/>BasePage + explicit waits"]
        DM["DriverManager<br/>ThreadLocal&lt;WebDriver&gt;"]
        DF["DriverFactory<br/>chrome · firefox · edge<br/>local · headless · Grid"]
    end

    subgraph API["API layer"]
        APISteps["API step definitions"]
        Services["AuthService · BookingService<br/>HealthService"]
        Specs2["SpecFactory<br/>Request/Response specs"]
        TM["TokenManager<br/>cached token + TTL"]
        POJO["Lombok/Jackson POJOs<br/>JSON Schemas"]
    end

    Config["ConfigManager<br/>-D → ENV → config-env → config"]
    Hooks["Hooks<br/>screenshot on failure<br/>HTTP log on failure"]
    Allure[("Allure results<br/>+ Cucumber HTML")]

    UIF --> Runner
    APIF --> Runner
    Runner --> UISteps & APISteps
    Pico -. injects .-> UISteps & APISteps
    UISteps --> Pages --> DM --> DF
    APISteps --> Services --> Specs2
    Services --> TM
    Services --> POJO
    DF --> Config
    Specs2 --> Config
    Runner --> Hooks --> Allure
    DF -->|remote=true| Grid["Selenium Grid<br/>docker compose"]
    Specs2 --> RB["restful-booker"]
    DF --> SD["saucedemo.com"]
```

## Coverage

| Area | Feature | Scenarios | Executions | What is verified |
|---|---|---:|---:|---|
| UI | Sign-in | 3 | 10 | Every account type, locked-out account, 4 invalid-credential cases |
| UI | Catalogue | 3 | 6 | Sort by name/price in both directions, cart badge, remove from catalogue |
| UI | Cart & checkout | 3 | 5 | Cart contents and prices, 3 form-validation errors, end-to-end purchase with total = items + tax |
| UI | Session | 2 | 2 | Sign-out protects pages, reset app state empties cart |
| UI | Known defects | 6 | 6 | problem_user, error_user, visual_user, performance_glitch_user |
| API | Health | 1 | 1 | Service availability |
| API | Auth | 2 | 2 | Token issued + schema; invalid credentials (known defect) |
| API | Booking CRUD | 6 | 8 | Create + schema, get by id, filter by name/check-in/check-out, PUT, PATCH, DELETE |
| API | Access control & errors | 2 | 4 | PUT/PATCH/DELETE without a valid token are refused and change nothing; unknown id → 404 |
| API | Known defects | 5 | 5 | Status-code and validation defects |
| | **Total** | **33** | **49** | **Default run (`not @known-bug`): 37 · Smoke: 6 · Known defects: 12** |

Tags: `@ui` `@api` `@smoke` `@regression` `@known-bug`, plus one `@BUG-…` id per defect.

## Key design decisions

Full reasoning is in [docs/DECISIONS.md](docs/DECISIONS.md). Briefly:

- **One runner, tags for everything.** UI and API share hooks, reporting and CI. `-Dcucumber.filter.tags` picks any slice.
- **Parallel by scenario.** TestNG DataProvider threads plus a `ThreadLocal` driver; `remove()` in a `finally` block so pooled threads never leak sessions.
- **PicoContainer, not Spring.** Scenario-scoped state through constructor injection, with no application context to boot.
- **Plain `By` locators, no PageFactory, no `Thread.sleep`.** Elements are resolved when used, through explicit waits, so React re-renders cannot cause stale elements.
- **API service layer returns raw responses.** Steps can assert the API's real (sometimes wrong) status codes. Setup calls validate themselves with a `ResponseSpecification`.
- **Logs only when they help.** HTTP exchanges are buffered per scenario and attached to the report only when the scenario fails, with secrets masked.
- **Known defects are honest failing tests.** They assert the correct behaviour, are excluded from the default run by tag, and are documented as bug reports.
- **Self-contained data.** Each API scenario creates its own booking with DataFaker, which matters because restful-booker resets its data periodically.

## How to run

**Prerequisites:** JDK 21, Maven 3.9+, Chrome and/or Firefox. Docker is needed only for the Grid.
Browser drivers are downloaded automatically by Selenium Manager.

```bash
# Default run: everything except @known-bug, Chrome, 4 parallel threads
mvn clean test

# By tag
mvn clean test -Dcucumber.filter.tags="@smoke"
mvn clean test -Dcucumber.filter.tags="@api and not @known-bug"
mvn clean test -Dcucumber.filter.tags="@known-bug"          # reproduce the documented defects

# By browser, headless, thread count
mvn clean test -Dbrowser=firefox
mvn clean test -Dbrowser=edge -Dheadless=true
mvn clean test -Dthreads=8

# CI profile locally (headless, longer waits)
mvn clean test -Denv=ci
```

> **Windows PowerShell:** quote the whole property, e.g. `mvn clean test "-Dcucumber.filter.tags=@api and @smoke"`.

**On a Selenium Grid (Docker):**

```bash
docker compose up -d                       # hub + Chrome + Firefox nodes, console at http://localhost:4444/ui
mvn clean test -Dremote=true -Dbrowser=firefox
docker compose down
```

**Reports:**

```bash
mvn allure:serve                           # builds the Allure report from target/allure-results and opens it
# Cucumber HTML report: target/cucumber-reports/cucumber.html
```

Every value in `src/test/resources/config/config.properties` can be overridden with `-Dkey=value` or an environment variable (`grid.url` → `GRID_URL`).

## CI/CD

[`.github/workflows/ci.yml`](.github/workflows/ci.yml)

| Trigger | Scope |
|---|---|
| Pull request | `@smoke` on Chrome (UI + API) and Firefox (UI) |
| Push to `main` | `@regression` on both browsers, report published |
| Nightly 02:00 UTC | `@regression` on both browsers, report published |
| Manual (`workflow_dispatch`) | Any tag expression, e.g. `@known-bug` to re-check defects |

Maven dependencies are cached. Allure results and the Cucumber report are uploaded as artifacts. The Allure report, with trend history per browser, is published to **[GitHub Pages](https://nihattekiner.github.io/java-bdd-hybrid-framework/)**.

> One-time setup after the first push: *Settings → Pages → Build and deployment → Deploy from a branch → `gh-pages` / root*.

## Screenshots

| Allure overview | Failed scenario with screenshot |
|---|---|
| ![Allure overview](docs/images/allure-overview.png) | ![Failed scenario](docs/images/allure-failed-scenario.png) |

## Project structure

```
java-bdd-hybrid-framework/
├── .github/
│   ├── workflows/ci.yml                 # matrix, smoke on PR, nightly regression, Allure → Pages
│   └── pages/index.html                 # landing page linking the per-browser reports
├── docs/
│   ├── DECISIONS.md                     # architecture decision records
│   ├── BUG_REPORTS.md                   # 12 defects, each backed by a scenario
│   └── images/                          # README screenshots
├── src/test/
│   ├── java/io/github/nihattekiner/framework/
│   │   ├── runners/TestRunner.java      # single Cucumber + TestNG runner, parallel DataProvider
│   │   ├── config/ConfigManager.java    # -D → ENV → config-<env> → config
│   │   ├── context/                     # UiContext, ApiContext (PicoContainer, per scenario)
│   │   ├── hooks/                       # UiHooks (browser + screenshot), ApiHooks (HTTP log on failure)
│   │   ├── support/Money.java
│   │   ├── ui/
│   │   │   ├── driver/                  # DriverManager (ThreadLocal), DriverFactory, BrowserType
│   │   │   ├── pages/                   # BasePage + Login, Inventory, Cart, Checkout pages
│   │   │   ├── components/              # HeaderComponent (cart badge, burger menu)
│   │   │   └── steps/                   # Login, Inventory, CartCheckout, Session, KnownDefect
│   │   └── api/
│   │       ├── client/                  # SpecFactory, TokenManager, AuthMode, recording filter
│   │       ├── services/                # AuthService, BookingService, HealthService
│   │       ├── models/                  # Booking, BookingDates, CreatedBooking, Auth* POJOs
│   │       ├── data/BookingDataFactory.java
│   │       └── steps/                   # Common, Health, Auth, Booking, BookingNegative
│   └── resources/
│       ├── features/ui/                 # login, inventory, cart_checkout, session, known_bugs_ui
│       ├── features/api/                # health, auth, booking, booking_negative, known_bugs_api
│       ├── schemas/                     # JSON Schemas (draft-04)
│       ├── config/                      # config.properties, config-local, config-ci
│       └── allure.properties · cucumber.properties · logback-test.xml
├── docker-compose.yml                   # Selenium Grid: hub + chrome + firefox
├── pom.xml
└── LICENSE · .editorconfig · .gitignore
```

## How this maps to real-world work

In my previous role I designed and maintained **BDD hybrid frameworks** for enterprise web applications with the same core stack: Java, Selenium WebDriver, Cucumber and RestAssured, with tests executed in **Azure DevOps** pipelines. That code is private, so this repository rebuilds the same architecture in public:

| Enterprise project | This repository |
|---|---|
| Gherkin written with business analysts, shared UI + API step library | `features/ui` + `features/api` in one suite, business-language steps |
| Thread-safe parallel execution to keep regression under the release window | `ThreadLocal` driver, DataProvider parallelism, configurable threads |
| Environment-specific configuration (test, UAT, pre-prod) | Layered `ConfigManager` with `-Denv` overlays |
| Azure DevOps pipelines: PR validation, nightly regression, published reports | GitHub Actions: smoke on PR, nightly regression, Allure on GitHub Pages |
| Defects logged in the tracker with reproducible evidence | `@known-bug` scenarios + [BUG_REPORTS.md](docs/BUG_REPORTS.md) with screenshots and HTTP logs |

## License

[MIT](LICENSE) © Kazım Nihat Tekiner
