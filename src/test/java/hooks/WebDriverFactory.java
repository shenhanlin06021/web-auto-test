package hooks;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.safari.SafariDriver;
import org.openqa.selenium.safari.SafariOptions;
import utils.ConfigReader;

import java.io.File;
import java.time.Duration;

/**
 * Factory class for creating WebDriver instances.
 * Supports multiple browsers and configurations.
 */
public class WebDriverFactory {
    private static final Logger logger = LogManager.getLogger(WebDriverFactory.class);

    /**
     * Creates a WebDriver instance based on configuration.
     *
     * @return WebDriver instance
     */
    public static WebDriver createDriver() {
        String browserType = ConfigReader.getProperty("browser.type", "chrome").toLowerCase();
        boolean headless = Boolean.parseBoolean(ConfigReader.getProperty("browser.headless", "false"));
        int implicitWaitSeconds = Integer.parseInt(ConfigReader.getProperty("browser.implicitWait", "10"));
        int pageLoadTimeoutSeconds = Integer.parseInt(ConfigReader.getProperty("browser.pageLoadTimeout", "30"));
        
        logger.info("Creating WebDriver for browser: {}, headless: {}", browserType, headless);
        
        WebDriver driver;
        
        switch (browserType) {
            case "chrome":
                driver = createChromeDriver(headless);
                break;
            case "firefox":
                driver = createFirefoxDriver(headless);
                break;
            case "edge":
                driver = createEdgeDriver(headless);
                break;
            case "safari":
                driver = createSafariDriver();
                break;
            default:
                logger.warn("Unsupported browser type: {}. Defaulting to Chrome.", browserType);
                driver = createChromeDriver(headless);
        }
        
        // Configure timeouts
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWaitSeconds));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(pageLoadTimeoutSeconds));
        driver.manage().window().maximize();
        
        return driver;
    }

    /**
     * Creates a Chrome WebDriver instance.
     *
     * @param headless Whether to run in headless mode
     * @return ChromeDriver instance
     */
    private static WebDriver createChromeDriver(boolean headless) {
        try {
            // Use WebDriverManager to setup ChromeDriver
            WebDriverManager.chromedriver().setup();
            
            ChromeOptions options = new ChromeOptions();
            if (headless) {
                options.addArguments("--headless");
            }
            
            // Add additional Chrome options from configuration
            String additionalOptions = ConfigReader.getProperty("chrome.options", "");
            if (!additionalOptions.isEmpty()) {
                for (String option : additionalOptions.split(",")) {
                    options.addArguments(option.trim());
                }
            }
            
            // Common options for stability
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--disable-gpu");
            
            logger.info("Chrome WebDriver created successfully");
            return new ChromeDriver(options);
        } catch (Exception e) {
            logger.error("Failed to create Chrome WebDriver using WebDriverManager. Trying local driver.", e);
            
            // Fallback to local driver if WebDriverManager fails
            String driverPath = new File("driver/chromedriver.exe").getAbsolutePath();
            System.setProperty("webdriver.chrome.driver", driverPath);
            
            ChromeOptions options = new ChromeOptions();
            if (headless) {
                options.addArguments("--headless");
            }
            
            logger.info("Chrome WebDriver created using local driver: {}", driverPath);
            return new ChromeDriver(options);
        }
    }

    /**
     * Creates a Firefox WebDriver instance.
     *
     * @param headless Whether to run in headless mode
     * @return FirefoxDriver instance
     */
    private static WebDriver createFirefoxDriver(boolean headless) {
        try {
            // Use WebDriverManager to setup FirefoxDriver
            WebDriverManager.firefoxdriver().setup();
            
            FirefoxOptions options = new FirefoxOptions();
            if (headless) {
                options.addArguments("-headless");
            }
            
            // Add additional Firefox options from configuration
            String additionalOptions = ConfigReader.getProperty("firefox.options", "");
            if (!additionalOptions.isEmpty()) {
                for (String option : additionalOptions.split(",")) {
                    options.addArguments(option.trim());
                }
            }
            
            logger.info("Firefox WebDriver created successfully");
            return new FirefoxDriver(options);
        } catch (Exception e) {
            logger.error("Failed to create Firefox WebDriver using WebDriverManager. Trying local driver.", e);
            
            // Fallback to local driver if WebDriverManager fails
            String driverPath = new File("driver/geckodriver.exe").getAbsolutePath();
            System.setProperty("webdriver.gecko.driver", driverPath);
            
            FirefoxOptions options = new FirefoxOptions();
            if (headless) {
                options.addArguments("-headless");
            }
            
            logger.info("Firefox WebDriver created using local driver: {}", driverPath);
            return new FirefoxDriver(options);
        }
    }

    /**
     * Creates an Edge WebDriver instance.
     *
     * @param headless Whether to run in headless mode
     * @return EdgeDriver instance
     */
    private static WebDriver createEdgeDriver(boolean headless) {
        try {
            // Use WebDriverManager to setup EdgeDriver
            WebDriverManager.edgedriver().setup();
            
            EdgeOptions options = new EdgeOptions();
            if (headless) {
                options.addArguments("--headless");
            }
            
            // Add additional Edge options from configuration
            String additionalOptions = ConfigReader.getProperty("edge.options", "");
            if (!additionalOptions.isEmpty()) {
                for (String option : additionalOptions.split(",")) {
                    options.addArguments(option.trim());
                }
            }
            
            logger.info("Edge WebDriver created successfully");
            return new EdgeDriver(options);
        } catch (Exception e) {
            logger.error("Failed to create Edge WebDriver using WebDriverManager. Trying local driver.", e);
            
            // Fallback to local driver if WebDriverManager fails
            String driverPath = new File("driver/msedgedriver.exe").getAbsolutePath();
            System.setProperty("webdriver.edge.driver", driverPath);
            
            EdgeOptions options = new EdgeOptions();
            if (headless) {
                options.addArguments("--headless");
            }
            
            logger.info("Edge WebDriver created using local driver: {}", driverPath);
            return new EdgeDriver(options);
        }
    }

    /**
     * Creates a Safari WebDriver instance.
     *
     * @return SafariDriver instance
     */
    private static WebDriver createSafariDriver() {
        // Safari doesn't support headless mode
        SafariOptions options = new SafariOptions();
        
        // Add additional Safari options from configuration if needed
        
        logger.info("Safari WebDriver created successfully");
        return new SafariDriver(options);
    }

    /**
     * Quits the WebDriver instance safely.
     *
     * @param driver WebDriver instance to quit
     */
    public static void quitDriver(WebDriver driver) {
        if (driver != null) {
            try {
                driver.quit();
                logger.info("WebDriver quit successfully");
            } catch (Exception e) {
                logger.error("Error quitting WebDriver", e);
            }
        }
    }
}