package hooks;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.BeforeStep;
import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import utils.ConfigReader;
import utils.LoggerUtil;
import utils.ScreenshotUtil;

/**
 * Hooks class for Cucumber test execution.
 * Contains methods that run before and after scenarios and steps.
 */
public class Hooks {
    private static final Logger logger = LogManager.getLogger(Hooks.class);
    private final TestContext context;
    private WebDriver driver;
    private ScreenshotUtil screenshotUtil;

    /**
     * Constructor for Hooks.
     *
     * @param context TestContext injected by Cucumber-Picocontainer
     */
    public Hooks(TestContext context) {
        this.context = context;
        this.driver = context.getDriver();
        this.screenshotUtil = new ScreenshotUtil(this.driver);
    }

    /**
     * Runs before each scenario.
     *
     * @param scenario Cucumber scenario
     */
    @Before
    public void beforeScenario(Scenario scenario) {
        String scenarioName = scenario.getName();
        LoggerUtil.setTestContext("Cucumber", scenarioName);
        LoggerUtil.logTestStart(logger, "Cucumber", scenarioName);

        // 设置当前场景到 TestContext，用于步骤内截图
        context.setCurrentScenario(scenario);

        // Refresh references in case of different object lifecycle
        this.driver = context.getDriver();
        this.screenshotUtil = new ScreenshotUtil(this.driver);

        // Set up test environment based on configuration
        String browser = ConfigReader.getProperty("browser.type");
        String appUrl = ConfigReader.getProperty("app.url");
        logger.info("Test environment - Browser: {}, URL: {}", browser, appUrl);
    }

    /**
     * Runs after each scenario.
     *
     * @param scenario Cucumber scenario
     */
    @After
    public void afterScenario(Scenario scenario) {
        String scenarioName = scenario.getName();
        boolean isFailed = scenario.isFailed();

        if (isFailed) {
            logger.error("Scenario failed: {}", scenarioName);
            takeScreenshot(scenario);
        } else {
            logger.info("Scenario passed: {}", scenarioName);
        }

        String status = isFailed ? "FAILED" : "PASSED";
        LoggerUtil.logTestEnd(logger, "Cucumber", scenarioName, status);
        LoggerUtil.clearTestContext();

        // Tear down WebDriver
        context.tearDown();
    }

    /**
     * Runs before each step.
     *
     * @param scenario Cucumber scenario
     */
    @BeforeStep
    public void beforeStep(Scenario scenario) {
        // Optionally log step information
    }

    /**
     * Runs after each step.
     *
     * @param scenario Cucumber scenario
     */
    @AfterStep
    public void afterStep(Scenario scenario) {
        // Take screenshot after each step if configured
        if (Boolean.parseBoolean(ConfigReader.getProperty("screenshot.afterEachStep", "false"))) {
            takeScreenshot(scenario);
        }

        // Take screenshot after failed steps
        if (scenario.isFailed() && Boolean.parseBoolean(ConfigReader.getProperty("screenshot.onFailure", "true"))) {
            takeScreenshot(scenario);
        }
    }

    /**
     * Takes a screenshot and attaches it to the scenario.
     *
     * @param scenario Cucumber scenario
     */
    private void takeScreenshot(Scenario scenario) {
        if (driver instanceof TakesScreenshot) {
            try {
                byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
                String screenshotName = scenario.getName().replaceAll("\\s+", "_") + "_" + System.currentTimeMillis();
                scenario.attach(screenshot, "image/png", screenshotName);

                if (Boolean.parseBoolean(ConfigReader.getProperty("screenshot.saveToFile", "true"))) {
                    screenshotUtil.takeScreenshot(screenshotName);
                }

                logger.info("Screenshot taken: {}", screenshotName);
            } catch (Exception e) {
                logger.error("Failed to take screenshot", e);
            }
        }
    }
}