# `features` — the test cases, written in plain English

Every `.feature` file describes the behaviour of one area in **Gherkin**, a structured plain-English format that business people, testers and developers can all read. Cucumber executes each sentence by calling the matching Java method in `src/test/java/.../steps`.

| Folder | Content | Catalog |
|---|---|---|
| `ui/` | Swag Labs website tests (Selenium) | [ui/README.md](ui/README.md) |
| `api/` | restful-booker API tests (RestAssured) | [api/README.md](api/README.md) |

## Gherkin keywords

| Keyword | Meaning | Example |
|---|---|---|
| `Feature:` | Title of the file: the area being tested. The lines under it (`As a … I want … So that …`) explain who needs it and why; they are documentation only. | `Feature: Shopping cart` |
| `Background:` | Steps that run **before every scenario** of this file (shared preconditions). | `Given the customer is signed in as "standard_user"` |
| `Scenario:` | One test case: a concrete example of behaviour. | `Scenario: Removing a product on the cart page` |
| `Scenario Outline:` | A test case template that runs once per row of its `Examples` table. `<name>` placeholders are filled from the table columns. | `Scenario Outline: Sign-in is rejected for <case>` |
| `Examples:` | The data rows of a Scenario Outline. A file can have several `Examples` blocks with their own titles and tags. | see `login.feature` |
| `Given` | Precondition: the starting state. | `Given a booking exists` |
| `When` | The action. | `When the client deletes the booking` |
| `Then` | The expected outcome (an assertion). | `Then the response status is 404` |
| `And` / `But` | Continues the previous Given/When/Then for readability. | `And the cart is empty` |
| `| a | b |` after a step | A **data table** passed to that step (lists of products, field/value pairs). | `the cart contains:` |
| `#` | Comment line, ignored. | `# ---- create` |
| `"…"` in a step | A value passed to Java as a `{string}` parameter. | `"standard_user"` |

## Tags (`@…`)

Tags are labels placed above a `Feature`, `Scenario` or `Examples` block. A tag on a Feature applies to all its scenarios.

| Tag | Meaning | Used for |
|---|---|---|
| `@ui` | Browser test. Starts and stops a browser through `UiHooks`. | `mvn test -Dcucumber.filter.tags="@ui"` |
| `@api` | API test. HTTP calls are logged on failure through `ApiHooks`. | `-Dcucumber.filter.tags="@api"` |
| `@smoke` | The few most important scenarios: a fast "is it basically working?" check (run on every pull request). | `-Dcucumber.filter.tags="@smoke"` |
| `@regression` | The full functional suite (run nightly and on every push to `main`). | `-Dcucumber.filter.tags="@regression"` |
| `@known-bug` | Scenario that asserts the **correct** behaviour of a feature that is currently broken in the application. It fails on purpose and is excluded from the default run. | `-Dcucumber.filter.tags="@known-bug"` |
| `@TC-UI-…` / `@TC-API-…` | Unique test case id, so a test can be referenced and run alone. | `-Dcucumber.filter.tags="@TC-UI-047"` |
| `@BUG-UI-…` / `@BUG-API-…` | Id of the bug report in `docs/BUG_REPORTS.md` that this scenario proves. | `-Dcucumber.filter.tags="@BUG-API-005"` |

Tag expressions can be combined: `"@ui and @smoke"`, `"@api and not @known-bug"`, `"@TC-UI-003 or @TC-UI-007"`.

## Input placeholders

Gherkin trims spaces at the start and end of table cells, so some inputs are written as placeholders and expanded by `TestText`:

| Placeholder | Becomes | Example |
|---|---|---|
| `[space]` | one space | `[space]standard_user` → `" standard_user"` |
| `[cxN]` | character `c` repeated `N` times | `[ax300]` → 300 × `a` |

## Writing a new test case

1. Pick the right feature file (or create one under `ui/` or `api/` with the `@ui` / `@api` tag on the Feature).
2. Write the scenario with existing sentences where possible: see the step tables in `src/test/java/.../ui/steps/README.md` and `.../api/steps/README.md`.
3. Add `@regression`, a new unique `@TC-…` id, and `@smoke` only if it is business-critical.
4. If a sentence does not exist yet, run the scenario once: Cucumber prints a ready-made Java method skeleton for the missing step. Add it to the matching step class.
5. Add the test case to the catalog table in this folder's `ui/README.md` or `api/README.md`.
