package utils;

import io.cucumber.java.Scenario;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

/**
 * 用于在 Step Definition 内部进行截图的工具类。
 * 支持将截图附加到 Cucumber 报告中，并保存到文件系统。
 */
public class StepScreenshotUtil {
    private static final Logger logger = LogManager.getLogger(StepScreenshotUtil.class);
    private WebDriver driver;
    private ScreenshotUtil fileScreenshotUtil;
    
    /**
     * 构造函数
     *
     * @param driver WebDriver 实例
     */
    public StepScreenshotUtil(WebDriver driver) {
        this.driver = driver;
        this.fileScreenshotUtil = new ScreenshotUtil(driver);
    }
    
    /**
     * 在 Step 内部截图并附加到 Cucumber 报告
     *
     * @param scenario Cucumber 场景对象
     * @param stepDescription 步骤描述，用于截图命名
     */
    public void takeStepScreenshot(Scenario scenario, String stepDescription) {
        if (driver == null || scenario == null) {
            logger.error("WebDriver or Scenario is null, cannot take screenshot");
            return;
        }
        
        try {
            // 检查是否启用了步骤内截图
            boolean stepScreenshotEnabled = ConfigReader.getBooleanProperty("screenshot.inStep", true);
            if (!stepScreenshotEnabled) {
                logger.debug("Step screenshot is disabled in configuration");
                return;
            }
            
            // 生成截图
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            String timestamp = String.valueOf(System.currentTimeMillis());
            String screenshotName = String.format("%s_%s_%s", 
                scenario.getName().replaceAll("\\s+", "_"), 
                stepDescription.replaceAll("\\s+", "_"), 
                timestamp);
            
            // 附加到 Cucumber 报告
            scenario.attach(screenshot, "image/png", screenshotName);
            
            // 保存到文件系统（如果配置启用）
            if (ConfigReader.getBooleanProperty("screenshot.saveToFile", true)) {
                fileScreenshotUtil.takeScreenshot(screenshotName);
            }
            
            logger.info("Step screenshot taken: {} - {}", stepDescription, screenshotName);
            
        } catch (Exception e) {
            logger.error("Failed to take step screenshot for: {}", stepDescription, e);
        }
    }
    
    /**
     * 快速截图方法，使用当前时间戳作为描述
     *
     * @param scenario Cucumber 场景对象
     */
    public void takeStepScreenshot(Scenario scenario) {
        takeStepScreenshot(scenario, "step_" + System.currentTimeMillis());
    }
    
    /**
     * 在特定操作前后截图
     *
     * @param scenario Cucumber 场景对象
     * @param actionDescription 操作描述
     * @param action 要执行的操作
     */
    public void screenshotAroundAction(Scenario scenario, String actionDescription, Runnable action) {
        // 操作前截图
        takeStepScreenshot(scenario, "before_" + actionDescription);
        
        try {
            // 执行操作
            action.run();
            
            // 操作后截图
            takeStepScreenshot(scenario, "after_" + actionDescription);
            
        } catch (Exception e) {
            // 异常时也截图
            takeStepScreenshot(scenario, "error_" + actionDescription);
            throw e;
        }
    }
    
    /**
     * 批量截图 - 在多个操作之间自动截图
     *
     * @param scenario Cucumber 场景对象
     * @param actions 操作列表，每个元素是 [描述, 操作] 的数组
     */
    @SafeVarargs
    public final void batchScreenshot(Scenario scenario, java.util.function.Supplier<String>... actions) {
        for (int i = 0; i < actions.length; i++) {
            try {
                String description = actions[i].get();
                takeStepScreenshot(scenario, String.format("step_%d_%s", i + 1, description));
                
                // 添加小延迟确保页面状态稳定
                Thread.sleep(500);
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.warn("Screenshot batch interrupted", e);
                break;
            } catch (Exception e) {
                logger.error("Error in batch screenshot at step {}", i + 1, e);
            }
        }
    }
}
