# `hooks` — automatic before/after code

**In one sentence:** hooks run by themselves around every scenario, so no scenario has to remember to open or close a browser or to collect evidence.

## Annotations used here

| Annotation | Meaning |
|---|---|
| `@Before("@ui")` | Run this method **before** every scenario that has the `@ui` tag. |
| `@After("@ui")` | Run this method **after** every scenario that has the `@ui` tag, even if the scenario failed. |
| `@Before("@api")` / `@After("@api")` | Same, for scenarios tagged `@api`. |
| `Scenario scenario` (parameter) | Cucumber passes in the current scenario: its name, whether it failed (`isFailed()`), and `attach(...)` to add files to the reports. |

## `UiHooks.java`

| Method | What it does |
|---|---|
| `startBrowser(Scenario)` | Opens a browser for this scenario (`DriverManager.startDriver()`). |
| `captureEvidenceAndQuit(Scenario)` | If the scenario failed: takes a screenshot and saves the page address, attached to both the Cucumber and the Allure report. Then **always** closes the browser, even when the screenshot itself fails. |

## `ApiHooks.java`

| Method | What it does |
|---|---|
| `resetExchangeBuffer()` | Empties the list of recorded HTTP calls before the scenario starts. |
| `attachExchangesOnFailure(Scenario)` | If the scenario failed: writes every recorded request and response (tokens and passwords masked) to the log and attaches them to the report. Then empties the list. |
