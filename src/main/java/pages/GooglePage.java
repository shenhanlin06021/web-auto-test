package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.support.FindBy;
import utils.ConfigReader;

import java.time.Duration;
import java.util.List;

/**
 * Page Object for Google Search.
 * Supports opening Google homepage, accepting consent if present, performing searches, and inspecting results.
 */
public class GooglePage extends BasePage {
    private static final Logger logger = LogManager.getLogger(GooglePage.class);

    @FindBy(name = "q")
    private WebElement searchInput;

    // Results container and result titles
    private final By resultsContainer = By.cssSelector("div#search");
    private final By resultTitles = By.cssSelector("div#search h3");

    // Common selectors for consent dialog (varies by region)
    private final By consentIframe = By.cssSelector("iframe[name*='consent'], iframe[src*='consent'], iframe[name*='callout']");
    private final By consentAcceptButton = By.cssSelector("#L2AGLb, button[aria-label='Accept all'], button[aria-label='I agree']");

    public GooglePage(WebDriver driver) {
        super(driver);
    }

    /**
     * Opens the Google home page.
     * The URL can be configured via `google.url`, default is https://www.google.com
     * @return GooglePage for chaining
     */
    public GooglePage openHomePage() {
        String url = ConfigReader.getProperty("google.url", "https://www.google.com");
        logger.info("Navigating to Google home page: {}", url);
        navigateTo(url);
        acceptConsentIfPresent();
        return this;
    }

    /**
     * Attempts to accept the Google consent dialog if it appears.
     */
    public void acceptConsentIfPresent() {
        try {
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(0));
            // Try switching into consent iframe if present
            List<WebElement> iframes = findElements(consentIframe);
            if (!iframes.isEmpty()) {
                try {
                    driver.switchTo().frame(iframes.get(0));
                } catch (Exception ignored) { }
            }

            List<WebElement> buttons = findElements(consentAcceptButton);
            if (!buttons.isEmpty()) {
                logger.info("Consent dialog detected. Clicking accept.");
                buttons.get(0).click();
                // Return to default content in case we switched into an iframe
                try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}
                waitUtil.waitForPageLoad();
            } else {
                // Return to default content if we switched
                try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}
            }
        } catch (Exception e) {
            logger.debug("No consent dialog handled or error while handling consent: {}", e.getMessage());
            try { driver.switchTo().defaultContent(); } catch (Exception ignored) {}
        } finally {
            // Restore default implicit wait from configuration
            try {
                int implicitWait = Integer.parseInt(ConfigReader.getProperty("browser.implicitWait", "10"));
                driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(implicitWait));
            } catch (Exception ignored) {}
        }
    }

    /**
     * Performs a Google search by typing the query and pressing ENTER.
     * @param query search keywords
     * @return GooglePage for chaining
     */
    public GooglePage search(String query) {
        logger.info("Searching on Google for: {}", query);
        waitUtil.waitForElementVisible(searchInput);
        type(searchInput, query);
        searchInput.sendKeys(Keys.ENTER);
        waitUtil.waitForPageLoad();
        // Wait until results container or at least one result title is present
        try {
            waitUtil.waitForElementPresent(resultsContainer, 10);
        } catch (Exception ignored) {}
        return this;
    }

    /**
     * Checks whether there are any search results.
     */
    public boolean hasResults() {
        List<WebElement> titles = findElements(resultTitles);
        boolean has = titles != null && !titles.isEmpty();
        logger.info("Google search has results: {}", has);
        return has;
    }

    /**
     * Returns the text of the first result title, or empty string if none.
     */
    public String getTopResultText() {
        List<WebElement> titles = findElements(resultTitles);
        if (titles != null && !titles.isEmpty()) {
            String text = getText(titles.get(0));
            logger.info("Top result title: {}", text);
            return text;
        }
        return "";
    }
}