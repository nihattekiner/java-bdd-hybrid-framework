package io.github.nihattekiner.framework.runners;

import io.cucumber.testng.AbstractTestNGCucumberTests;
import io.cucumber.testng.CucumberOptions;
import org.testng.annotations.DataProvider;

/**
 * Single entry point for UI and API scenarios.
 *
 * <p>Tag selection: the default expression below excludes {@code @known-bug}. Override at runtime with
 * {@code -Dcucumber.filter.tags="@api and @smoke"}; the system property wins over the annotation.
 *
 * <p>Parallelism: every scenario is one DataProvider row. The pool size comes from the Surefire
 * property {@code dataproviderthreadcount} ({@code -Dthreads=N}, default 4).
 */
@CucumberOptions(
        features = "src/test/resources/features",
        glue = "io.github.nihattekiner.framework",
        tags = "not @known-bug",
        plugin = {
                "summary",
                "html:target/cucumber-reports/cucumber.html",
                "json:target/cucumber-reports/cucumber.json",
                "rerun:target/cucumber-reports/rerun.txt",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        monochrome = true
)
public class TestRunner extends AbstractTestNGCucumberTests {

    @Override
    @DataProvider(parallel = true)
    public Object[][] scenarios() {
        return super.scenarios();
    }
}
