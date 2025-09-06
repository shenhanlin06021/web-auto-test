package runners;

import org.junit.runner.RunWith;
import io.cucumber.junit.Cucumber;
import io.cucumber.junit.CucumberOptions;

/**
 * Parallel test runner for Cucumber tests.
 * Uses JUnit to run Cucumber features in parallel.
 * 
 * To use this runner, configure the maven-surefire-plugin with parallel execution settings.
 */
@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features",
        glue = {"stepDefinitions", "hooks"},
        plugin = {
                "pretty",
                "html:target/parallel-cucumber-reports/cucumber-pretty.html",
                "json:target/parallel-cucumber-reports/CucumberTestReport.json",
                "junit:target/parallel-cucumber-reports/CucumberTestReport.xml",
                "io.qameta.allure.cucumber7jvm.AllureCucumber7Jvm"
        },
        monochrome = true,
        dryRun = false,
        tags = "not @ignore"
)
public class ParallelTestRunner {
    // This class is empty. It's just a runner for parallel execution.
}