package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;
import utils.LoggerUtil;
import utils.ScreenshotUtil;
import utils.WaitUtil;

import java.util.List;

/**
 * 所有页面对象的基类。
 * 为页面交互提供通用功能。
 */
public abstract class BasePage {
    protected WebDriver driver;
    protected WaitUtil waitUtil;
    protected ScreenshotUtil screenshotUtil;
    protected Actions actions;
    protected JavascriptExecutor jsExecutor;
    protected static final Logger logger = LogManager.getLogger(BasePage.class);

    /**
     * BasePage 的构造函数。
     *
     * @param driver WebDriver 实例
     */
    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtil = new WaitUtil(driver);
        this.screenshotUtil = new ScreenshotUtil(driver);
        this.actions = new Actions(driver);
        this.jsExecutor = (JavascriptExecutor) driver;
        PageFactory.initElements(driver, this);
    }

    /**
     * 获取页面标题。
     *
     * @return 页面标题
     */
    public String getPageTitle() {
        return driver.getTitle();
    }

    /**
     * 获取当前 URL。
     *
     * @return 当前 URL
     */
    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    /**
     * 点击元素。
     *
     * @param element 要点击的 WebElement
     */
    protected void click(WebElement element) {
        try {
            waitUtil.waitForElementClickable(element);
            LoggerUtil.logAction(logger, "Click", element.toString());
            element.click();
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to click element", e);
            throw e;
        }
    }

    /**
     * 使用 JavaScript 点击元素。
     *
     * @param element 要点击的 WebElement
     */
    protected void clickUsingJS(WebElement element) {
        try {
            waitUtil.waitForElementVisible(element);
            LoggerUtil.logAction(logger, "JS Click", element.toString());
            jsExecutor.executeScript("arguments[0].click();", element);
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to JS click element", e);
            throw e;
        }
    }

    /**
     * 在输入字段中输入文本。
     *
     * @param element 要输入文本的 WebElement
     * @param text 要输入的文本
     */
    protected void type(WebElement element, String text) {
        try {
            waitUtil.waitForElementVisible(element);
            element.clear();
            LoggerUtil.logAction(logger, "Type: " + text, element.toString());
            element.sendKeys(text);
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to type text", e);
            throw e;
        }
    }

    /**
     * 根据可见文本从下拉菜单中选择选项。
     *
     * @param element 下拉菜单 WebElement
     * @param visibleText 要选择的文本
     */
    protected void selectByVisibleText(WebElement element, String visibleText) {
        try {
            waitUtil.waitForElementVisible(element);
            Select select = new Select(element);
            LoggerUtil.logAction(logger, "Select: " + visibleText, element.toString());
            select.selectByVisibleText(visibleText);
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to select by visible text", e);
            throw e;
        }
    }

    /**
     * 根据值从下拉菜单中选择选项。
     *
     * @param element 下拉菜单 WebElement
     * @param value 要选择的值
     */
    protected void selectByValue(WebElement element, String value) {
        try {
            waitUtil.waitForElementVisible(element);
            Select select = new Select(element);
            LoggerUtil.logAction(logger, "Select by value: " + value, element.toString());
            select.selectByValue(value);
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to select by value", e);
            throw e;
        }
    }

    /**
     * 检查元素是否显示。
     *
     * @param element 要检查的 WebElement
     * @return 如果元素显示则返回 true，否则返回 false
     */
    protected boolean isElementDisplayed(WebElement element) {
        try {
            return element.isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }
    
    /**
     * 检查元素是否被选中。
     *
     * @param element 要检查的 WebElement
     * @return 如果元素被选中则返回 true，否则返回 false
     */
    protected boolean isSelected(WebElement element) {
        try {
            return element.isSelected();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }
    
    /**
     * 检查元素是否可用。
     *
     * @param element 要检查的 WebElement
     * @return 如果元素可用则返回 true，否则返回 false
     */
    protected boolean isElementEnabled(WebElement element) {
        try {
            return element.isEnabled();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }
    
    /**
     * 从下拉元素中获取选中选项的文本。
     *
     * @param element 下拉菜单 WebElement
     * @return 选中选项的文本
     */
    protected String getSelectedOption(WebElement element) {
        try {
            waitUtil.waitForElementVisible(element);
            Select select = new Select(element);
            LoggerUtil.logAction(logger, "Get selected option", element.toString());
            return select.getFirstSelectedOption().getText();
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to get selected option", e);
            throw e;
        }
    }

    /**
     * 检查元素是否在 DOM 中存在。
     *
     * @param by 用于查找元素的定位器
     * @return 如果元素存在则返回 true，否则返回 false
     */
    protected boolean isElementExists(By by) {
        try {
            return !driver.findElements(by).isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 悬停在元素上。
     *
     * @param element 要悬停的 WebElement
     */
    protected void hoverOver(WebElement element) {
        try {
            waitUtil.waitForElementVisible(element);
            LoggerUtil.logAction(logger, "Hover", element.toString());
            actions.moveToElement(element).perform();
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to hover over element", e);
            throw e;
        }
    }

    /**
     * 滚动到元素。
     *
     * @param element 要滚动到的 WebElement
     */
    protected void scrollToElement(WebElement element) {
        try {
            LoggerUtil.logAction(logger, "Scroll to", element.toString());
            jsExecutor.executeScript("arguments[0].scrollIntoView(true);", element);
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to scroll to element", e);
            throw e;
        }
    }

    /**
     * 从元素中获取文本。
     *
     * @param element 要获取文本的 WebElement
     * @return 元素的文本
     */
    protected String getText(WebElement element) {
        try {
            waitUtil.waitForElementVisible(element);
            return element.getText();
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to get text from element", e);
            throw e;
        }
    }

    /**
     * Gets attribute value from an element.
     *
     * @param element WebElement to get attribute from
     * @param attribute Attribute name
     * @return Attribute value
     */
    protected String getAttribute(WebElement element, String attribute) {
        try {
            waitUtil.waitForElementVisible(element);
            return element.getAttribute(attribute);
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to get attribute from element", e);
            throw e;
        }
    }

    /**
     * Switches to a frame.
     *
     * @param frameElement Frame WebElement
     */
    protected void switchToFrame(WebElement frameElement) {
        try {
            waitUtil.waitForElementVisible(frameElement);
            LoggerUtil.logAction(logger, "Switch to frame", frameElement.toString());
            driver.switchTo().frame(frameElement);
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to switch to frame", e);
            throw e;
        }
    }

    /**
     * Switches back to the default content.
     */
    protected void switchToDefaultContent() {
        try {
            LoggerUtil.logAction(logger, "Switch to default content", "");
            driver.switchTo().defaultContent();
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to switch to default content", e);
            throw e;
        }
    }

    /**
     * Accepts an alert.
     *
     * @return Alert text
     */
    protected String acceptAlert() {
        try {
            Alert alert = driver.switchTo().alert();
            String alertText = alert.getText();
            LoggerUtil.logAction(logger, "Accept alert: " + alertText, "");
            alert.accept();
            return alertText;
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to accept alert", e);
            throw e;
        }
    }

    /**
     * Dismisses an alert.
     *
     * @return Alert text
     */
    protected String dismissAlert() {
        try {
            Alert alert = driver.switchTo().alert();
            String alertText = alert.getText();
            LoggerUtil.logAction(logger, "Dismiss alert: " + alertText, "");
            alert.dismiss();
            return alertText;
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to dismiss alert", e);
            throw e;
        }
    }

    /**
     * 截取当前页面的屏幕快照。
     *
     * @param testName 用于截图文件名的测试名称
     * @return 保存的截图文件路径
     */
    protected String takeScreenshot(String testName) {
        return screenshotUtil.takeScreenshot(testName);
    }

    /**
     * Takes a screenshot and attaches it to the Allure report.
     *
     * @param testName Name of the test for the screenshot title
     * @return The screenshot as a byte array
     */
    protected byte[] takeScreenshotForAllure(String testName) {
        return screenshotUtil.takeScreenshotForAllure(testName);
    }

    /**
     * Refreshes the current page.
     */
    protected void refreshPage() {
        LoggerUtil.logAction(logger, "Refresh page", getCurrentUrl());
        driver.navigate().refresh();
        waitUtil.waitForPageLoad();
    }

    /**
     * 导航到指定 URL。
     *
     * @param url 要导航到的 URL
     */
    protected void navigateTo(String url) {
        LoggerUtil.logAction(logger, "Navigate to", url);
        driver.get(url);
        waitUtil.waitForPageLoad();
    }

    /**
     * Executes JavaScript.
     *
     * @param script JavaScript to execute
     * @param args Arguments for the script
     * @return Result of the script execution
     */
    protected Object executeScript(String script, Object... args) {
        try {
            return jsExecutor.executeScript(script, args);
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to execute JavaScript", e);
            throw e;
        }
    }

    /**
     * Finds elements by locator.
     *
     * @param locator By locator
     * @return List of WebElements
     */
    protected List<WebElement> findElements(By locator) {
        try {
            return driver.findElements(locator);
        } catch (Exception e) {
            LoggerUtil.logException(logger, "Failed to find elements", e);
            throw e;
        }
    }
}