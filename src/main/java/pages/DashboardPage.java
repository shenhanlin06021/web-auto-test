package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utils.ConfigReader;

import java.util.List;

/**
 * Page Object for the dashboard page.
 * Contains all elements and actions related to the dashboard functionality.
 */
public class DashboardPage extends BasePage {
    private static final Logger logger = LogManager.getLogger(DashboardPage.class);

    @FindBy(id = "dashboardTitle")
    private WebElement dashboardTitle;

    @FindBy(className = "dashboard-widget")
    private List<WebElement> dashboardWidgets;

    @FindBy(id = "refreshButton")
    private WebElement refreshButton;

    @FindBy(id = "exportButton")
    private WebElement exportButton;

    @FindBy(id = "dateRangePicker")
    private WebElement dateRangePicker;

    @FindBy(id = "filterDropdown")
    private WebElement filterDropdown;

    @FindBy(className = "filter-option")
    private List<WebElement> filterOptions;

    /**
     * Constructor for DashboardPage.
     *
     * @param driver WebDriver instance
     */
    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Navigates to the dashboard page.
     *
     * @return DashboardPage instance for method chaining
     */
    public DashboardPage navigateToDashboardPage() {
        String dashboardUrl = ConfigReader.getProperty("app.url") + "/dashboard";
        logger.info("Navigating to dashboard page: {}", dashboardUrl);
        navigateTo(dashboardUrl);
        return this;
    }

    /**
     * Gets the dashboard title text.
     *
     * @return Dashboard title text
     */
    public String getDashboardTitle() {
        logger.info("Getting dashboard title");
        waitUtil.waitForElementVisible(dashboardTitle);
        return getText(dashboardTitle);
    }

    /**
     * Gets the number of dashboard widgets.
     *
     * @return Number of dashboard widgets
     */
    public int getWidgetCount() {
        logger.info("Getting widget count");
        return dashboardWidgets.size();
    }

    /**
     * Clicks the refresh button.
     *
     * @return DashboardPage instance for method chaining
     */
    public DashboardPage clickRefresh() {
        logger.info("Clicking refresh button");
        click(refreshButton);
        waitUtil.waitForPageLoad();
        return this;
    }

    /**
     * Clicks the export button.
     *
     * @return DashboardPage instance for method chaining
     */
    public DashboardPage clickExport() {
        logger.info("Clicking export button");
        click(exportButton);
        return this;
    }

    /**
     * Selects a date range.
     *
     * @param dateRange Date range to select
     * @return DashboardPage instance for method chaining
     */
    public DashboardPage selectDateRange(String dateRange) {
        logger.info("Selecting date range: {}", dateRange);
        click(dateRangePicker);
        // Assuming there's a dropdown with date range options
        // This would need to be adjusted based on the actual implementation
        selectByVisibleText(dateRangePicker, dateRange);
        return this;
    }

    /**
     * Opens the filter dropdown.
     *
     * @return DashboardPage instance for method chaining
     */
    public DashboardPage openFilterDropdown() {
        logger.info("Opening filter dropdown");
        click(filterDropdown);
        waitUtil.waitForElementsVisible(filterOptions);
        return this;
    }

    /**
     * Selects a filter option.
     *
     * @param filterOption Filter option to select
     * @return DashboardPage instance for method chaining
     */
    public DashboardPage selectFilterOption(String filterOption) {
        logger.info("Selecting filter option: {}", filterOption);
        openFilterDropdown();
        
        // Find and click the matching filter option
        for (WebElement option : filterOptions) {
            if (getText(option).equals(filterOption)) {
                click(option);
                logger.info("Filter option selected: {}", filterOption);
                break;
            }
        }
        
        waitUtil.waitForPageLoad();
        return this;
    }

    /**
     * Gets the text of a specific widget by index.
     *
     * @param index Widget index (0-based)
     * @return Widget text or empty string if index is out of bounds
     */
    public String getWidgetText(int index) {
        if (index >= 0 && index < dashboardWidgets.size()) {
            String widgetText = getText(dashboardWidgets.get(index));
            logger.info("Getting text from widget at index {}: {}", index, widgetText);
            return widgetText;
        }
        logger.warn("Widget index out of bounds: {}", index);
        return "";
    }

    /**
     * Checks if the dashboard page is loaded.
     *
     * @return true if dashboard page is loaded, false otherwise
     */
    public boolean isDashboardLoaded() {
        boolean titleDisplayed = isElementDisplayed(dashboardTitle);
        boolean widgetsPresent = !dashboardWidgets.isEmpty();
        logger.info("Checking if dashboard is loaded: {}", (titleDisplayed && widgetsPresent));
        return titleDisplayed && widgetsPresent;
    }
}