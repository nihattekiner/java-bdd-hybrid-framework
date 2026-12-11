# java-bdd-hybrid-framework

**A production-style BDD test automation framework: Selenium UI tests and RestAssured API tests in one Cucumber suite, run in parallel, reported with Allure, and executed by GitHub Actions.**

[![CI](https://github.com/nihattekiner/java-bdd-hybrid-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/nihattekiner/java-bdd-hybrid-framework/actions/workflows/ci.yml)
![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Selenium](https://img.shields.io/badge/Selenium-4.46-43B02A?logo=selenium)
![Cucumber](https://img.shields.io/badge/Cucumber-7.34-23D96C?logo=cucumber)
![RestAssured](https://img.shields.io/badge/RestAssured-5.5-blue)
[![Allure Report](https://img.shields.io/badge/Allure-live%20report-ff6c37)](https://nihattekiner.github.io/java-bdd-hybrid-framework/)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

| | |
|---|---|
| **Website under test** | [Swag Labs: saucedemo.com](https://www.saucedemo.com), a demo e-commerce site: sign-in, catalogue, cart, checkout |
| **API under test** | [restful-booker](https://restful-booker.herokuapp.com/apidoc/index.html), a demo hotel-booking REST API: auth and booking CRUD |
| **Test cases** | **79 scenarios → 138 executions** (each Scenario Outline row counts once): 48 UI / 31 API |
| **Default run** | **118 executions** (everything except `@known-bug`) · **Smoke:** 6 |
| **Defects documented** | **19** (10 UI, 9 API), each reproducible by a tagged scenario → [docs/BUG_REPORTS.md](docs/BUG_REPORTS.md) |

---

## Contents

1. [What is tested](#1-what-is-tested)
2. [Tech stack](#2-tech-stack)
3. [Architecture](#3-architecture)
4. [Installation from zero](#4-installation-from-zero)
5. [Get the project](#5-get-the-project)
6. [First run: verify your setup](#6-first-run-verify-your-setup)
7. [Running tests](#7-running-tests)
8. [Reports](#8-reports)
9. [Configuration](#9-configuration)
10. [Project structure and folder guides](#10-project-structure-and-folder-guides)
11. [Key design decisions](#11-key-design-decisions)
12. [CI/CD with GitHub Actions](#12-cicd-with-github-actions)
13. [Troubleshooting](#13-troubleshooting)
14. [Adding a new test](#14-adding-a-new-test)
15. [How this maps to real-world work](#15-how-this-maps-to-real-world-work)

---

## 1. What is tested

| Area | File | Scenarios | Executions | Highlights |
|---|---|---:|---:|---|
| UI · Sign-in | `login.feature` | 7 | 32 | 6 account types, 17 invalid-input variants (empty, one character, wrong case, leading/trailing spaces, SQL injection, script tag, 300 characters, non-ASCII), error dismissal, password masking, Enter key, 6 protected pages |
| UI · Catalogue | `inventory.feature` | 11 | 14 | Product data, default and 4 sort orders, cart badge 0/1/3/6, button state, product details, refresh persistence |
| UI · Cart | `cart.feature` | 5 | 5 | Contents and prices, quantity, remove down to zero, Continue Shopping, empty cart |
| UI · Checkout | `checkout.feature` | 10 | 17 | Required fields, unusual valid input (Turkish characters, apostrophes, 50-char names), Cancel on both steps, 8% tax, totals, full purchase, buying every product |
| UI · Session | `session.feature` | 5 | 5 | Sign-out protection, Back button, Reset App State, menu links |
| UI · Known defects | `known_bugs_ui.feature` | 10 | 11 | problem_user, error_user, visual_user, performance_glitch_user, empty-cart checkout, whitespace names |
| API · Health | `health.feature` | 1 | 1 | Service availability |
| API · Auth | `auth.feature` | 4 | 11 | Token + JSON schema, 9 ways a token must not be issued, wrong status code (known defect) |
| API · Booking | `booking.feature` | 14 | 25 | Create (7 variants), read as JSON and XML, list, 6 filters, empty result, PUT with token and Basic auth, PATCH (5 variants), delete |
| API · Negative | `booking_negative.feature` | 4 | 9 | 6 unauthorised write combinations change nothing, unknown and non-numeric id, double delete |
| API · Known defects | `known_bugs_api.feature` | 8 | 8 | Wrong status codes, missing input validation |
| | **Total** | **79** | **138** | |

Every test case has an id (`@TC-UI-047`, `@TC-API-023`, `@BUG-API-005`) and is listed with its type (positive, negative, edge, ...) in the catalogs: [UI catalog](src/test/resources/features/ui/README.md) · [API catalog](src/test/resources/features/api/README.md).

## 2. Tech stack

| Tool | Version | Role |
|---|---|---|
| Java (JDK) | 21 | Programming language |
| Maven | 3.9+ | Build tool: downloads libraries, compiles, runs tests |
| Selenium WebDriver | 4.46 | Controls the browser. **Selenium Manager** (built in) downloads browser drivers automatically |
| Cucumber | 7.34 | Runs scenarios written in Gherkin (plain English) |
| TestNG | 7.11 | Test engine; runs scenarios in parallel |
| PicoContainer | (Cucumber) | Shares per-scenario state between step classes |
| RestAssured | 5.5.6 | HTTP client and assertions for API tests |
| JSON Schema Validator | 5.5.6 | Checks API responses against JSON Schemas |
| Jackson | 2.19 | Converts JSON ⇄ Java objects |
| Lombok | 1.18.38 | Generates getters, setters and builders at compile time |
| AssertJ | 3.27 | Readable assertions, including soft assertions |
| DataFaker | 2.4 | Realistic random test data |
| Allure | 2.35 (adapter), 2.34 (report) | Rich HTML report with history and attachments |
| SLF4J + Logback | 2.0 / 1.5 | Logging |
| Docker Compose | any | Optional local Selenium Grid |
| GitHub Actions | — | CI: smoke on pull requests, nightly regression, report on GitHub Pages |

## 3. Architecture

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

**How one test runs:** Maven starts `TestRunner` → Cucumber reads a scenario → a hook opens a browser (UI) or clears the HTTP log (API) → each sentence calls its step method → step methods use page objects or services → assertions check the result → the hook attaches a screenshot or HTTP log if the scenario failed and closes the browser → results go to the Cucumber and Allure reports.

## 4. Installation from zero

Everything below is free. You need **Git**, **JDK 21**, **Maven** and at least one **browser**. An IDE is recommended. Docker and Node.js are optional.

| Tool | Required? | Why |
|---|---|---|
| Git | Yes | Download the code and track changes |
| JDK 21 | Yes | Compile and run Java |
| Maven 3.9+ | Yes | Download libraries and run the tests |
| Chrome, Firefox or Edge | Yes (one is enough) | UI tests drive a real browser |
| IntelliJ IDEA Community | Recommended | Read, edit and run tests comfortably |
| Docker Desktop | Optional | Run tests on a local Selenium Grid |
| Node.js | **Not required** | Only an optional way to install the Allure command-line tool (see 4.7) |

### 4.1 Git

| OS | Install | Check |
|---|---|---|
| Windows | Download from https://git-scm.com/download/win and install with the default options. ([GitHub Desktop](https://desktop.github.com/) is a friendly visual alternative and includes Git.) | `git --version` |
| macOS | `xcode-select --install` or `brew install git` | `git --version` |
| Linux (Debian/Ubuntu) | `sudo apt update && sudo apt install -y git` | `git --version` |

### 4.2 Java Development Kit (JDK) 21

Use **JDK 21** (an LTS release). Newer JDKs may not be supported by the Lombok version used here.

| OS | Install |
|---|---|
| Windows | Download the **Temurin 21** `.msi` from https://adoptium.net, run it and tick **"Set JAVA_HOME variable"** and **"Add to PATH"**. Or: `winget install EclipseAdoptium.Temurin.21.JDK`. Oracle JDK 21 also works. |
| macOS | `brew install --cask temurin@21` |
| Linux | `sudo apt install -y openjdk-21-jdk` |

**Check** in a *new* terminal:

```bash
java -version      # must show version "21..."
```

**JAVA_HOME** (needed by Maven if `java` is not found):

- **Windows:** press `Win + R`, type `sysdm.cpl`, then **Advanced** → **Environment Variables** → under *User variables* click **New**. Name: `JAVA_HOME`. Value: the JDK folder, e.g. `C:\Program Files\Java\jdk-21` (run `where java` and remove the trailing `\bin\java.exe`).
- **macOS:** add `export JAVA_HOME=$(/usr/libexec/java_home -v 21)` to `~/.zshrc`.
- **Linux:** add `export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64` to `~/.bashrc`.

### 4.3 Maven

**Windows (step by step):**

1. Open https://maven.apache.org/download.cgi and download the **Binary zip archive** (`apache-maven-3.x.y-bin.zip`).
2. Create the folder `C:\tools` and extract the zip into it, so that `C:\tools\apache-maven-3.x.y\bin\mvn.cmd` exists.
3. Press `Win + R`, type `sysdm.cpl`, then **Advanced** → **Environment Variables** → under *User variables* select **Path** → **Edit** → **New**, and paste `C:\tools\apache-maven-3.x.y\bin`. Click **OK** on all windows.
4. Open a **new** Command Prompt (old windows do not see the change).

| OS | Install |
|---|---|
| macOS | `brew install maven` |
| Linux | `sudo apt install -y maven` (or use [SDKMAN!](https://sdkman.io): `sdk install maven`) |

**Check:**

```bash
mvn -v             # shows "Apache Maven 3.x" and "Java version: 21..."
```

### 4.4 Browsers

Install at least one of **Google Chrome**, **Mozilla Firefox** or **Microsoft Edge** (Edge is preinstalled on Windows). You do **not** need to download chromedriver or geckodriver: Selenium Manager downloads the matching driver automatically on the first run.

### 4.5 IDE: IntelliJ IDEA (recommended)

1. Install **IntelliJ IDEA Community Edition** from https://www.jetbrains.com/idea/download.
2. **File → Open** → choose the project folder (the one containing `pom.xml`) → **Open as Project**. IntelliJ detects Maven and downloads the libraries.
3. **File → Project Structure → Project → SDK**: choose JDK 21.
4. **Settings → Plugins**: install **Cucumber for Java** and **Gherkin**. You can then Ctrl+click a sentence in a `.feature` file to jump to its Java method, and run a single scenario with the green ▶ icon.
5. **Settings → Build, Execution, Deployment → Compiler → Annotation Processors**: tick **Enable annotation processing** (needed for Lombok; the Lombok plugin is bundled in recent IntelliJ versions).

VS Code also works with the *Extension Pack for Java* and *Cucumber (Gherkin) Full Support* extensions.

### 4.6 Docker Desktop (optional: Selenium Grid)

Only needed to run tests with `-Dremote=true`.

1. Install Docker Desktop from https://www.docker.com/products/docker-desktop (on Windows it uses WSL 2; follow the installer).
2. Start Docker Desktop and check: `docker --version` and `docker compose version`.

### 4.7 Node.js (optional, not needed by the tests)

The framework is pure Java; **Node.js is not used by any test**. Its only use here is an alternative way to install the Allure command-line tool, which itself is optional because `mvn allure:serve` (section 8) downloads Allure automatically.

If you want the standalone Allure CLI anyway:

| Option | Command |
|---|---|
| With Node.js (install the LTS version from https://nodejs.org, then) | `npm install -g allure-commandline` |
| Windows with Scoop | `scoop install allure` |
| macOS | `brew install allure` |

Check with `allure --version` (Allure needs Java on the PATH).

## 5. Get the project

**Command line:**

```bash
git clone https://github.com/nihattekiner/java-bdd-hybrid-framework.git
cd java-bdd-hybrid-framework
```

**GitHub Desktop:** **File → Clone repository → URL**, paste `https://github.com/nihattekiner/java-bdd-hybrid-framework`, and choose a local folder.

## 6. First run: verify your setup

Run these from the project folder (where `pom.xml` is). The first command downloads all libraries (a few minutes the first time).

```bash
mvn -q test-compile                                          # 1. compiles; no output means success
mvn clean test -Dcucumber.filter.tags="@api and @smoke"      # 2. 3 API tests, no browser
mvn clean test -Dcucumber.filter.tags="@ui and @smoke"       # 3. 3 UI tests, Chrome opens
mvn clean test                                               # 4. full default run (118 executions)
```

Each run ends with a line such as `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` and `BUILD SUCCESS`.

> **Windows PowerShell and cmd:** put the whole property in quotes: `mvn clean test "-Dcucumber.filter.tags=@api and @smoke"`.

## 7. Running tests

### By tag

```bash
mvn clean test -Dcucumber.filter.tags="@smoke"                    # most important checks
mvn clean test -Dcucumber.filter.tags="@regression"               # full functional suite
mvn clean test -Dcucumber.filter.tags="@ui"                       # all browser tests (incl. known bugs, see below)
mvn clean test -Dcucumber.filter.tags="@api and not @known-bug"   # API without known defects
mvn clean test -Dcucumber.filter.tags="@known-bug"                # reproduce all 19 documented defects (they fail by design)
mvn clean test -Dcucumber.filter.tags="@TC-UI-047"                # one test case by id
mvn clean test -Dcucumber.filter.tags="@TC-UI-003 or @TC-UI-007"  # several ids
```

When you pass your own tag expression it **replaces** the default `not @known-bug`, so add `and not @known-bug` if you want to keep them out.

### Browser, headless, parallelism

```bash
mvn clean test -Dbrowser=firefox             # chrome (default) | firefox | edge
mvn clean test -Dheadless=true               # no browser window
mvn clean test -Dthreads=8                   # scenarios in parallel (default 4)
mvn clean test -Dthreads=1                   # one at a time, easiest to watch and debug
mvn clean test -Denv=ci                      # use config-ci.properties (headless, longer waits)
```

### On a Selenium Grid (Docker)

```bash
docker compose up -d                         # starts hub + Chrome node + Firefox node
#   Grid console: http://localhost:4444/ui
mvn clean test -Dremote=true -Dbrowser=firefox
docker compose down                          # stops the Grid
```

### From IntelliJ

- Right-click `TestRunner.java` → **Run**: runs the default suite.
- Open a `.feature` file and click ▶ next to a `Scenario`: runs only that scenario (requires the Cucumber for Java plugin).

## 8. Reports

| Report | How to open | What you see |
|---|---|---|
| **Allure** | `mvn allure:serve` after a test run (downloads Allure the first time and opens a browser) | Dashboard, every scenario with its steps, durations, history in CI, and on failure: screenshot + page URL (UI) or full request/response log (API) |
| **Allure static files** | `mvn allure:report` → `target/site/allure-maven-plugin/index.html` | Same report as files you can zip and share |
| **Cucumber HTML** | Open `target/cucumber-reports/cucumber.html` in a browser | Single-file report with every step and attachments |
| **Cucumber JSON** | `target/cucumber-reports/cucumber.json` | Machine-readable results (for other tools) |
| **Rerun file** | `target/cucumber-reports/rerun.txt` | List of failed scenarios (file:line) |
| **Surefire / TestNG** | `target/surefire-reports/` | Maven's own test summary |
| **Console log** | The terminal | Each line shows the thread name, so parallel scenarios can be told apart |

Failure evidence is collected automatically by the hooks: you never need to add screenshot or logging code to a test.

## 9. Configuration

All settings live in `src/test/resources/config/`. Any value can be overridden without editing files:

```bash
mvn test -Dbrowser=edge -Dheadless=true -Dui.explicit.wait.seconds=20
BROWSER=firefox mvn test          # environment variable (macOS/Linux); on Windows: set BROWSER=firefox
```

Order of precedence: `-D` option → environment variable → `config-<env>.properties` → `config.properties`. The full list of keys is in [src/test/resources/config/README.md](src/test/resources/config/README.md).

The test JVM always runs with an `en_US` locale (set in `pom.xml`), so results are the same on a Turkish or any other regional Windows setup. See ADR-014.

## 10. Project structure and folder guides

Every Java package has a `package-info.java` (what the folder is for) and a `README.md` (what every class and method does, written for someone new to test automation).

```
java-bdd-hybrid-framework/
├── .github/
│   ├── workflows/ci.yml                 # CI pipeline
│   └── pages/index.html                 # landing page of the published reports
├── docs/
│   ├── DECISIONS.md                     # architecture decision records (why things are built this way)
│   ├── BUG_REPORTS.md                   # 19 defects as professional bug reports
│   └── images/                          # README screenshots
├── src/test/java/io/github/nihattekiner/framework/
│   ├── runners/        TestRunner: the start button                         → README.md
│   ├── config/         ConfigManager: where settings come from              → README.md
│   ├── context/        UiContext, ApiContext: per-scenario shared state     → README.md
│   ├── hooks/          UiHooks, ApiHooks: before/after every scenario       → README.md
│   ├── support/        Money, TestText: small helpers                       → README.md
│   ├── ui/                                                                  → README.md
│   │   ├── driver/     DriverManager, DriverFactory, BrowserType            → README.md
│   │   ├── pages/      BasePage + one class per page                        → README.md
│   │   ├── components/ HeaderComponent (cart icon, menu)                    → README.md
│   │   └── steps/      Java behind the UI sentences                         → README.md
│   └── api/                                                                 → README.md
│       ├── client/     SpecFactory, TokenManager, AuthMode, HTTP recorder   → README.md
│       ├── services/   HealthService, AuthService, BookingService           → README.md
│       ├── models/     Booking, BookingDates, ... (JSON as Java)            → README.md
│       ├── data/       BookingDataFactory (random test data)                → README.md
│       └── steps/      Java behind the API sentences                        → README.md
├── src/test/resources/
│   ├── features/       Gherkin guide, tags, how to add a test               → README.md
│   │   ├── ui/         login, inventory, cart, checkout, session, known_bugs_ui  → catalog README.md
│   │   └── api/        health, auth, booking, booking_negative, known_bugs_api   → catalog README.md
│   ├── schemas/        JSON Schemas for contract checks                     → README.md
│   ├── config/         config.properties (+ local, ci)                      → README.md
│   └── allure.properties · cucumber.properties · logback-test.xml
├── docker-compose.yml                   # Selenium Grid: hub + chrome + firefox
├── pom.xml                              # Maven: dependencies, plugins, parallelism, locale
└── LICENSE · .editorconfig · .gitignore
```

## 11. Key design decisions

Full reasoning in [docs/DECISIONS.md](docs/DECISIONS.md). Briefly:

- **One runner, tags for everything.** UI and API share hooks, reporting and CI; any slice runs with a tag expression.
- **Parallel by scenario.** TestNG DataProvider threads plus a `ThreadLocal` driver; `remove()` in a `finally` block so pooled threads never leak browsers.
- **PicoContainer, not Spring.** Scenario-scoped state through constructor injection, with no application context to start.
- **Plain `By` locators, no PageFactory, no `Thread.sleep`.** Elements are found when they are used, through explicit waits.
- **Service layer returns raw responses.** Tests can assert the API's real (sometimes wrong) status codes.
- **Logs only when they help.** HTTP exchanges are attached to the report only for failed scenarios, with tokens and passwords masked.
- **Known defects are honest failing tests**, excluded from the default run and documented as bug reports.
- **Self-contained data.** Each API scenario creates its own booking.
- **Locale-proof.** The test JVM runs in `en_US` after a real "Turkish I" bug in RestAssured was found on a Turkish machine (ADR-014).

## 12. CI/CD with GitHub Actions

[`.github/workflows/ci.yml`](.github/workflows/ci.yml)

| Trigger | What runs |
|---|---|
| Pull request | `@smoke` on Chrome (UI + API) and Firefox (UI) |
| Push to `main` | `@regression` on both browsers; report published |
| Nightly, 02:00 UTC | `@regression` on both browsers; report published |
| Manual (**Actions → CI → Run workflow**) | Any tag expression, e.g. `@known-bug` |

API tests run only in the Chrome job: they do not depend on the browser, and running them twice would double the load on a shared public API. Maven libraries are cached. Allure results and the Cucumber report are uploaded as artifacts of every run.

**One-time setup after the first push:**

1. **Settings → Actions → General → Workflow permissions**: select **Read and write permissions** (the report job pushes to the `gh-pages` branch).
2. Wait for the first run on `main` to finish; it creates the `gh-pages` branch.
3. **Settings → Pages → Build and deployment**: *Source* = **Deploy from a branch**, *Branch* = **gh-pages** / **(root)**.
4. The report appears at `https://nihattekiner.github.io/java-bdd-hybrid-framework/`, with one Allure report per browser and trend history.

## 13. Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `'mvn' is not recognized` / `command not found` | Maven's `bin` folder is not on the PATH, or the terminal was opened before you changed it. Redo 4.3 and open a **new** terminal. |
| `JAVA_HOME is not defined correctly` | Set `JAVA_HOME` to the JDK folder, not the `bin` folder (4.2). |
| Compilation errors mentioning Lombok or `java.lang.ExceptionInInitializerError` | You are on a JDK newer than 21. Install JDK 21 and point `JAVA_HOME` to it. |
| `WARNING: Unable to find CDP implementation matching 1xx` | Harmless: your Chrome is newer than the DevTools versions bundled with Selenium. The framework does not use DevTools. |
| Browser does not start / driver download fails | Selenium Manager needs internet access on the first run. Behind a corporate proxy, set `HTTPS_PROXY` or download the driver manually. |
| All negative API tests fail with `HttpResponseException` | Only possible if the locale setting was removed from `pom.xml`; restore the `argLine` (ADR-014). |
| API tests are slow or time out once | The free restful-booker server sleeps when idle and needs a few seconds to wake up. Re-run; the response-time budget is already generous. |
| An API test fails because a booking "disappeared" | restful-booker resets its data periodically; re-run. Every test creates its own data to keep this rare. |
| `-Dcucumber.filter.tags` seems ignored on Windows | Quote the whole property: `"-Dcucumber.filter.tags=@api and @smoke"`. |
| `docker compose up` fails on port 4444 | Another Grid or program uses the port: `docker ps`, stop it, retry. |
| Chrome node does not start on an Apple Silicon Mac | Replace `selenium/node-chrome` with `selenium/node-chromium` in `docker-compose.yml`. |
| `@known-bug` scenarios fail | Expected: they prove documented defects. They are excluded from the default run. |

## 14. Adding a new test

Short version (details in [src/test/resources/features/README.md](src/test/resources/features/README.md)):

1. Write a scenario in the right `.feature` file, reusing existing sentences (see the step tables in `ui/steps/README.md` and `api/steps/README.md`).
2. Tag it `@regression` and give it a new id such as `@TC-UI-065`.
3. If a sentence is new, run the scenario once: Cucumber prints a Java method skeleton. Paste it into the matching step class and call page objects or services from it.
4. Add the test to the catalog table in the feature folder's `README.md`.

## 15. How this maps to real-world work

In my previous roles I designed and maintained **BDD hybrid frameworks** for enterprise web applications with this core stack: Java, Selenium WebDriver, Cucumber and RestAssured, with tests executed in **Azure DevOps** pipelines. That code is private, so this repository rebuilds the same architecture in public.

| Enterprise project | This repository |
|---|---|
| Gherkin written with business analysts; shared UI + API step library | `features/ui` + `features/api` in one suite, business-language steps |
| Thread-safe parallel execution to keep regression inside the release window | `ThreadLocal` driver, DataProvider parallelism, configurable threads |
| Environment-specific configuration (test, UAT, pre-prod) | Layered `ConfigManager` with `-Denv` overlays |
| Azure DevOps pipelines: PR validation, nightly regression, published reports | GitHub Actions: smoke on PR, nightly regression, Allure on GitHub Pages |
| Defects logged in the tracker with reproducible evidence | `@known-bug` scenarios + [BUG_REPORTS.md](docs/BUG_REPORTS.md) with screenshots and HTTP logs |

### Screenshots

**Allure overview:** the latest CI run on Chrome: 118 test cases, all passing ([open the live report](https://nihattekiner.github.io/java-bdd-hybrid-framework/)).

![Allure overview of a CI run with 118 passing test cases](docs/images/allure-overview.png)

**A failed scenario with evidence:** known defect `BUG-UI-001` (`problem_user` sees the same image for every product). The assertion message lists the duplicated image, and the screenshot taken automatically by the `@After` hook shows the defect.

![Allure test result for BUG-UI-001 with the failure message and the attached screenshot](docs/images/allure-failed-scenario.png)

## License

[MIT](LICENSE) © Kazım Nihat Tekiner
