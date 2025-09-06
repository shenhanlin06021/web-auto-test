package utils;

import net.sourceforge.tess4j.ITesseract;
import net.sourceforge.tess4j.Tesseract;
import net.sourceforge.tess4j.TesseractException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.io.FileHandler;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 使用 OCR (Tesseract) 进行验证码识别的工具类。
 * 支持图像预处理以提高 OCR 准确性。
 */
public class CaptchaUtil {
    private static final Logger logger = LogManager.getLogger(CaptchaUtil.class);
    private WebDriver driver;
    private ITesseract tesseract;
    private String tempDir;

    /**
     * 使用 WebDriver 实例的构造函数。
     *
     * @param driver WebDriver 实例
     */
    public CaptchaUtil(WebDriver driver) {
        this.driver = driver;
        this.tesseract = new Tesseract();
        this.tempDir = ConfigReader.getProperty("captcha.temp.dir", System.getProperty("java.io.tmpdir"));
        
        // 配置 Tesseract
        String tessDataPath = ConfigReader.getProperty("tesseract.data.path", "");
        if (!tessDataPath.isEmpty()) {
            tesseract.setDatapath(tessDataPath);
        }
        
        // 设置语言 - 如果未指定则默认为英语
        tesseract.setLanguage(ConfigReader.getProperty("tesseract.language", "eng"));
        
        // 如果临时目录不存在则创建
        createTempDirectory();
    }

    /**
     * 如果验证码图像的临时目录不存在则创建它。
     */
    private void createTempDirectory() {
        try {
            Path path = Paths.get(tempDir);
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                logger.info("Created temporary directory for captcha: {}", tempDir);
            }
        } catch (IOException e) {
            logger.error("Failed to create temporary directory: {}", tempDir, e);
        }
    }

    /**
     * 从验证码元素中识别文本。
     *
     * @param captchaElement 包含验证码图像的 WebElement
     * @return 从验证码中识别的文本
     */
    public String recognizeCaptcha(WebElement captchaElement) {
        try {
            // 截取验证码元素的屏幕快照
            File captchaFile = captchaElement.getScreenshotAs(OutputType.FILE);
            String tempFilePath = tempDir + File.separator + "captcha_" + System.currentTimeMillis() + ".png";
            File tempFile = new File(tempFilePath);
            FileHandler.copy(captchaFile, tempFile);
            
            // 如果在配置中启用，则预处理图像
            if (ConfigReader.getBooleanProperty("captcha.preprocess", true)) {
                tempFile = preprocessImage(tempFile);
            }
            
            // 执行 OCR
            String result = tesseract.doOCR(tempFile);
            result = cleanupResult(result);
            
            logger.info("Captcha recognized: {}", result);
            
            // 如果配置了，则清理临时文件
            if (ConfigReader.getBooleanProperty("captcha.cleanup.temp", true)) {
                tempFile.delete();
            }
            
            return result;
        } catch (IOException | TesseractException e) {
            logger.error("Failed to recognize captcha", e);
            return "";
        }
    }

    /**
     * 预处理验证码图像以提高 OCR 准确性。
     *
     * @param inputFile 输入图像文件
     * @return 处理后的图像文件
     */
    private File preprocessImage(File inputFile) {
        try {
            BufferedImage image = ImageIO.read(inputFile);
            
            // 转换为灰度图像
            BufferedImage grayscale = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_BYTE_GRAY);
            Graphics2D g = grayscale.createGraphics();
            g.drawImage(image, 0, 0, null);
            g.dispose();
            
            // 应用阈值使其成为黑白图像
            int threshold = ConfigReader.getIntProperty("captcha.threshold", 127);
            for (int x = 0; x < grayscale.getWidth(); x++) {
                for (int y = 0; y < grayscale.getHeight(); y++) {
                    int rgb = grayscale.getRGB(x, y);
                    int gray = rgb & 0xFF;
                    if (gray < threshold) {
                        grayscale.setRGB(x, y, Color.BLACK.getRGB());
                    } else {
                        grayscale.setRGB(x, y, Color.WHITE.getRGB());
                    }
                }
            }
            
            // Scale the image if configured
            double scale = ConfigReader.getDoubleProperty("captcha.scale", 1.0);
            if (scale != 1.0) {
                int newWidth = (int) (grayscale.getWidth() * scale);
                int newHeight = (int) (grayscale.getHeight() * scale);
                BufferedImage scaledImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_BYTE_GRAY);
                Graphics2D g2 = scaledImage.createGraphics();
                g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                g2.drawImage(grayscale, 0, 0, newWidth, newHeight, null);
                g2.dispose();
                grayscale = scaledImage;
            }
            
            // Save the processed image
            String processedPath = inputFile.getAbsolutePath().replace(".", "_processed.");
            File outputFile = new File(processedPath);
            ImageIO.write(grayscale, "png", outputFile);
            
            logger.info("Image preprocessed: {}", outputFile.getAbsolutePath());
            return outputFile;
        } catch (IOException e) {
            logger.error("Failed to preprocess image", e);
            return inputFile; // Return original if processing fails
        }
    }

    /**
     * 通过移除不需要的字符来清理 OCR 结果。
     *
     * @param result 原始 OCR 结果
     * @return 清理后的结果
     */
    private String cleanupResult(String result) {
        if (result == null) return "";
        
        // Remove whitespace and newlines
        result = result.trim().replaceAll("\\s+", "");
        
        // Apply custom regex pattern if configured
        String pattern = ConfigReader.getProperty("captcha.cleanup.pattern", "");
        if (!pattern.isEmpty()) {
            result = result.replaceAll(pattern, "");
        }
        
        // Filter to only allowed characters if configured
        String allowedChars = ConfigReader.getProperty("captcha.allowed.chars", "");
        if (!allowedChars.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (char c : result.toCharArray()) {
                if (allowedChars.indexOf(c) >= 0) {
                    sb.append(c);
                }
            }
            result = sb.toString();
        }
        
        return result;
    }

    /**
     * 获取用于高级配置的 Tesseract 实例。
     *
     * @return Tesseract 实例
     */
    public ITesseract getTesseract() {
        return tesseract;
    }
}