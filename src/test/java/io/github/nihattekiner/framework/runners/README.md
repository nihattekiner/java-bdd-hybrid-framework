# `runners` — the start button

**In one sentence:** `TestRunner` is the class Maven runs when you type `mvn test`. It starts Cucumber, which then reads every `.feature` file and runs the matching Java steps.

## `TestRunner.java`

| Part | What it does |
|---|---|
| `@CucumberOptions(...)` | Settings for Cucumber, written as an annotation (a label in front of the class). |
| `features = "src/test/resources/features"` | Where the `.feature` files (the test scenarios in plain English) are. |
| `glue = "io.github.nihattekiner.framework"` | Which Java package to search for step definitions and hooks. "Glue" = the code that glues sentences to Java. |
| `tags = "not @known-bug"` | Which scenarios run by default: all of them except the documented bugs. Override with `-Dcucumber.filter.tags="..."`. |
| `plugin = {...}` | Which reports to write: a console summary, a Cucumber HTML report, a JSON report, a rerun file with failed scenarios, and Allure results. |
| `monochrome = true` | Plain console output without colour codes (easier to read in CI logs). |
| `extends AbstractTestNGCucumberTests` | Makes Cucumber run inside TestNG, the test engine Maven starts. |
| `scenarios()` + `@DataProvider(parallel = true)` | Hands every scenario to TestNG as one "row" and allows rows to run at the same time. How many at once is set by `-Dthreads=N` (default 4, see `pom.xml`). |

### Typical commands

```bash
mvn clean test                                             # default run
mvn clean test -Dcucumber.filter.tags="@smoke"             # only smoke tests
mvn clean test -Dcucumber.filter.tags="@TC-UI-047"         # one test case by id
mvn clean test -Dthreads=1                                 # one scenario at a time (easier debugging)
```
