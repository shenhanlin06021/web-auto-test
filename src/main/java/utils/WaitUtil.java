package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.function.Function;

/**
 * 用于处理 Selenium WebDriver 等待的工具类。
 * 提供显式等待和流畅等待的方法。
 */
public class WaitUtil {
    private static final Logger logger = LogManager.getLogger(WaitUtil.class);
    private WebDriver driver;
    private int defaultTimeoutSeconds;
    private int defaultPollingIntervalMs;

    /**
     * 使用默认超时时间和轮询间隔的构造函数。
     *
     * @param driver WebDriver 实例
     */
    public WaitUtil(WebDriver driver) {
        this.driver = driver;
        this.defaultTimeoutSeconds = ConfigReader.getIntProperty("explicit.wait");
        this.defaultPollingIntervalMs = 500;
    }

    /**
     * 使用自定义超时时间和轮询间隔的构造函数。
     *
     * @param driver WebDriver 实例
     * @param timeoutSeconds 超时时间（秒）
     * @param pollingIntervalMs 轮询间隔（毫秒）
     */
    public WaitUtil(WebDriver driver, int timeoutSeconds, int pollingIntervalMs) {
        this.driver = driver;
        this.defaultTimeoutSeconds = timeoutSeconds;
        this.defaultPollingIntervalMs = pollingIntervalMs;
    }

    /**
     * 等待元素变为可见。
     *
     * @param element 要等待的 WebElement
     * @return 元素可见后的 WebElement
     */
    public WebElement waitForElementVisible(WebElement element) {
        return waitForElementVisible(element, defaultTimeoutSeconds);
    }

    /**
     * 使用自定义超时时间等待元素变为可见。
     *
     * @param element 要等待的 WebElement
     * @param timeoutSeconds 自定义超时时间（秒）
     * @return 元素可见后的 WebElement
     */
    public WebElement waitForElementVisible(WebElement element, int timeoutSeconds) {
        try {
            logger.debug("Waiting for element to be visible: {}", element);
            return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(ExpectedConditions.visibilityOf(element));
        } catch (TimeoutException e) {
            logger.error("Element not visible after {} seconds: {}", timeoutSeconds, element, e);
            throw e;
        }
    }

    /**
     * 等待元素变为可点击。
     *
     * @param element 要等待的 WebElement
     * @return 元素可点击后的 WebElement
     */
    public WebElement waitForElementClickable(WebElement element) {
        return waitForElementClickable(element, defaultTimeoutSeconds);
    }

    /**
     * 使用自定义超时时间等待元素变为可点击。
     *
     * @param element 要等待的 WebElement
     * @param timeoutSeconds 自定义超时时间（秒）
     * @return 元素可点击后的 WebElement
     */
    public WebElement waitForElementClickable(WebElement element, int timeoutSeconds) {
        try {
            logger.debug("Waiting for element to be clickable: {}", element);
            return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(ExpectedConditions.elementToBeClickable(element));
        } catch (TimeoutException e) {
            logger.error("Element not clickable after {} seconds: {}", timeoutSeconds, element, e);
            throw e;
        }
    }

    /**
     * 等待元素在 DOM 中存在。
     *
     * @param locator 元素的 By 定位器
     * @return 元素存在后的 WebElement
     */
    public WebElement waitForElementPresent(By locator) {
        return waitForElementPresent(locator, defaultTimeoutSeconds);
    }

    /**
     * 使用自定义超时时间等待元素在 DOM 中存在。
     *
     * @param locator 元素的 By 定位器
     * @param timeoutSeconds 自定义超时时间（秒）
     * @return 元素存在后的 WebElement
     */
    public WebElement waitForElementPresent(By locator, int timeoutSeconds) {
        try {
            logger.debug("Waiting for element to be present: {}", locator);
            return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(ExpectedConditions.presenceOfElementLocated(locator));
        } catch (TimeoutException e) {
            logger.error("Element not present after {} seconds: {}", timeoutSeconds, locator, e);
            throw e;
        }
    }

    /**
     * 使用流畅等待等待自定义条件。
     *
     * @param <T> 期望的返回类型
     * @param condition 要等待的条件
     * @return 条件的结果
     */
    public <T> T waitForCondition(Function<WebDriver, T> condition) {
        return waitForCondition(condition, defaultTimeoutSeconds, defaultPollingIntervalMs);
    }

    /**
     * 使用流畅等待和自定义超时时间和轮询间隔等待自定义条件。
     *
     * @param <T> 期望的返回类型
     * @param condition 要等待的条件
     * @param timeoutSeconds 自定义超时时间（秒）
     * @param pollingIntervalMs 自定义轮询间隔（毫秒）
     * @return 条件的结果
     */
    public <T> T waitForCondition(Function<WebDriver, T> condition, int timeoutSeconds, int pollingIntervalMs) {
        try {
            logger.debug("Waiting for custom condition with timeout {} seconds", timeoutSeconds);
            return new FluentWait<>(driver)
                    .withTimeout(Duration.ofSeconds(timeoutSeconds))
                    .pollingEvery(Duration.ofMillis(pollingIntervalMs))
                    .ignoring(NoSuchElementException.class)
                    .ignoring(StaleElementReferenceException.class)
                    .until(condition);
        } catch (TimeoutException e) {
            logger.error("Custom condition not met after {} seconds", timeoutSeconds, e);
            throw e;
        }
    }

    /**
     * 等待页面完全加载。
     */
    public void waitForPageLoad() {
        waitForPageLoad(ConfigReader.getIntProperty("page.load.timeout"));
    }

    /**
     * 使用自定义超时时间等待页面完全加载。
     *
     * @param timeoutSeconds 自定义超时时间（秒）
     */
    public void waitForPageLoad(int timeoutSeconds) {
        try {
            logger.debug("Waiting for page to load completely");
            ExpectedCondition<Boolean> pageLoadCondition = driver -> {
                return ((JavascriptExecutor) driver).executeScript("return document.readyState").equals("complete");
            };
            new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).until(pageLoadCondition);
        } catch (TimeoutException e) {
            logger.error("Page did not load completely after {} seconds", timeoutSeconds, e);
            throw e;
        }
    }
    
    /**
     * 等待多个元素变为可见。
     *
     * @param elements 要等待的 WebElement 列表
     * @return 元素可见后的 WebElement 列表
     */
    public List<WebElement> waitForElementsVisible(List<WebElement> elements) {
        return waitForElementsVisible(elements, defaultTimeoutSeconds);
    }

    /**
     * 使用自定义超时时间等待多个元素变为可见。
     *
     * @param elements 要等待的 WebElement 列表
     * @param timeoutSeconds 自定义超时时间（秒）
     * @return 元素可见后的 WebElement 列表
     */
    public List<WebElement> waitForElementsVisible(List<WebElement> elements, int timeoutSeconds) {
        try {
            logger.debug("Waiting for elements to be visible: {}", elements);
            return new WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds))
                    .until(ExpectedConditions.visibilityOfAllElements(elements));
        } catch (TimeoutException e) {
            logger.error("Elements not visible after {} seconds: {}", timeoutSeconds, elements, e);
            throw e;
        }
    }
}
