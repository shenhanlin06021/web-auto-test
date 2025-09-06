package hooks;

import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import utils.StepScreenshotUtil;

import java.util.HashMap;
import java.util.Map;

/**
 * Test context class for sharing data between step definitions.
 * Uses Cucumber-Picocontainer for dependency injection.
 */
public class TestContext {
    private static final Logger logger = LogManager.getLogger(TestContext.class);
    private final WebDriver driver;
    private final Map<String, Object> scenarioContext;
    private final StepScreenshotUtil stepScreenshotUtil;
    private Scenario currentScenario;

    /**
     * Constructor for TestContext.
     * Initializes WebDriver and scenario context.
     */
    public TestContext() {
        logger.info("Initializing TestContext");
        this.driver = WebDriverFactory.createDriver();
        this.scenarioContext = new HashMap<>();
        this.stepScreenshotUtil = new StepScreenshotUtil(this.driver);
    }

    /**
     * Gets the WebDriver instance.
     *
     * @return WebDriver instance
     */
    public WebDriver getDriver() {
        return driver;
    }

    /**
     * Sets a context value.
     *
     * @param key   Context key
     * @param value Context value
     */
    public void setContext(String key, Object value) {
        logger.debug("Setting context: {} = {}", key, value);
        scenarioContext.put(key, value);
    }

    /**
     * Compatibility wrapper: setContextValue delegates to setContext
     *
     * @param key   Context key
     * @param value Context value
     */
    public void setContextValue(String key, Object value) {
        setContext(key, value);
    }

    /**
     * Gets a context value.
     *
     * @param key Context key
     * @param <T> Type of context value
     * @return Context value or null if not found
     */
    @SuppressWarnings("unchecked")
    public <T> T getContext(String key) {
        return (T) scenarioContext.get(key);
    }

    /**
     * Compatibility wrapper: getContextValue delegates to getContext
     *
     * @param key Context key
     * @param <T> Type of context value
     * @return Context value or null if not found
     */
    @SuppressWarnings("unchecked")
    public <T> T getContextValue(String key) {
        return (T) getContext(key);
    }

    /**
     * Gets a context value with a default value if not found.
     *
     * @param key          Context key
     * @param defaultValue Default value if key not found
     * @param <T>          Type of context value
     * @return Context value or default value if not found
     */
    @SuppressWarnings("unchecked")
    public <T> T getContext(String key, T defaultValue) {
        return (T) scenarioContext.getOrDefault(key, defaultValue);
    }

    /**
     * Checks if a context key exists.
     *
     * @param key Context key
     * @return true if key exists, false otherwise
     */
    public boolean containsKey(String key) {
        return scenarioContext.containsKey(key);
    }

    /**
     * Removes a context key.
     *
     * @param key Context key
     */
    public void removeContext(String key) {
        logger.debug("Removing context: {}", key);
        scenarioContext.remove(key);
    }

    /**
     * Clears all context values.
     */
    public void clearContext() {
        logger.debug("Clearing all context values");
        scenarioContext.clear();
    }

    /**
     * 设置当前场景对象
     *
     * @param scenario Cucumber 场景对象
     */
    public void setCurrentScenario(Scenario scenario) {
        this.currentScenario = scenario;
        logger.debug("Current scenario set: {}", scenario.getName());
    }
    
    /**
     * 获取当前场景对象
     *
     * @return Cucumber 场景对象
     */
    public Scenario getCurrentScenario() {
        return currentScenario;
    }
    
    /**
     * 获取步骤截图工具
     *
     * @return StepScreenshotUtil 实例
     */
    public StepScreenshotUtil getStepScreenshotUtil() {
        return stepScreenshotUtil;
    }
    
    /**
     * 在步骤内部截图的便利方法
     *
     * @param stepDescription 步骤描述
     */
    public void takeStepScreenshot(String stepDescription) {
        if (currentScenario != null) {
            stepScreenshotUtil.takeStepScreenshot(currentScenario, stepDescription);
        } else {
            logger.warn("Cannot take step screenshot: current scenario is null");
        }
    }
    
    /**
     * Closes the WebDriver instance.
     */
    public void tearDown() {
        logger.info("Tearing down TestContext");
        WebDriverFactory.quitDriver(driver);
    }
}