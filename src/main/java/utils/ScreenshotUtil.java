package utils;

// import io.qameta.allure.Attachment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * 截图工具类，用于在测试执行期间截取屏幕快照。
 * 支持将截图保存到文件系统并附加到 Allure 报告中。
 */
public class ScreenshotUtil {
    private static final Logger logger = LogManager.getLogger(ScreenshotUtil.class);
    private WebDriver driver;
    private String screenshotPath;

    /**
     * 使用 WebDriver 实例的构造函数。
     *
     * @param driver WebDriver 实例
     */
    public ScreenshotUtil(WebDriver driver) {
        this.driver = driver;
        this.screenshotPath = ConfigReader.getProperty("screenshot.path");
        createScreenshotDirectory();
    }

    /**
     * 如果截图目录不存在则创建它。
     */
    private void createScreenshotDirectory() {
        try {
            Path path = Paths.get(screenshotPath);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                logger.info("Created screenshot directory: {}", screenshotPath);
            }
        } catch (IOException e) {
            logger.error("Failed to create screenshot directory: {}", screenshotPath, e);
        }
    }

    /**
     * 截取屏幕快照并保存到文件系统。
     *
     * @param testName 用于截图文件名的测试名称
     * @return 保存的截图文件路径
     */
    public String takeScreenshot(String testName) {
        if (driver == null) {
            logger.error("WebDriver is null, cannot take screenshot");
            return null;
        }

        try {
            TakesScreenshot ts = (TakesScreenshot) driver;
            byte[] screenshot = ts.getScreenshotAs(OutputType.BYTES);
            String timestamp = new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
            String fileName = testName + "_" + timestamp + ".png";
            String filePath = screenshotPath + File.separator + fileName;

            try (FileOutputStream out = new FileOutputStream(filePath)) {
                out.write(screenshot);
            }

            logger.info("Screenshot saved to: {}", filePath);
            return filePath;
        } catch (Exception e) {
            logger.error("Failed to take screenshot", e);
            return null;
        }
    }

    /**
     * 截取屏幕快照并附加到 Allure 报告中。
     *
     * @param testName 用于截图标题的测试名称
     * @return 字节数组形式的截图
     */
    // @Attachment(value = "{testName}", type = "image/png")
    public byte[] takeScreenshotForAllure(String testName) {
        if (driver == null) {
            logger.error("WebDriver is null, cannot take screenshot for Allure");
            return null;
        }

        try {
            TakesScreenshot ts = (TakesScreenshot) driver;
            byte[] screenshot = ts.getScreenshotAs(OutputType.BYTES);
            logger.info("Screenshot taken for Allure report: {}", testName);
            return screenshot;
        } catch (Exception e) {
            logger.error("Failed to take screenshot for Allure", e);
            return null;
        }
    }

    /**
     * 在测试失败时截取屏幕快照并附加到 Allure 报告中。
     *
     * @param testName 用于截图标题的测试名称
     * @return 字节数组形式的截图
     */
    // @Attachment(value = "Failure in test: {testName}", type = "image/png")
    public byte[] takeScreenshotOnFailure(String testName) {
        logger.info("Taking screenshot on test failure: {}", testName);
        return takeScreenshotForAllure(testName);
    }
}