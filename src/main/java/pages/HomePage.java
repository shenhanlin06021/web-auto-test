package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object for the home page.
 * Contains all elements and actions related to the home page functionality.
 */
public class HomePage extends BasePage {
    private static final Logger logger = LogManager.getLogger(HomePage.class);

    @FindBy(id = "welcomeMessage")
    private WebElement welcomeMessage;

    @FindBy(id = "userProfile")
    private WebElement userProfileLink;

    @FindBy(id = "logout")
    private WebElement logoutButton;

    @FindBy(id = "dashboard")
    private WebElement dashboardLink;

    @FindBy(id = "settings")
    private WebElement settingsLink;

    @FindBy(id = "notifications")
    private WebElement notificationsIcon;

    @FindBy(id = "searchBox")
    private WebElement searchBox;

    @FindBy(id = "searchButton")
    private WebElement searchButton;

    /**
     * Constructor for HomePage.
     *
     * @param driver WebDriver instance
     */
    public HomePage(WebDriver driver) {
        super(driver);
    }

    /**
     * Gets the welcome message text.
     *
     * @return Welcome message text
     */
    public String getWelcomeMessage() {
        logger.info("Getting welcome message");
        waitUtil.waitForElementVisible(welcomeMessage);
        return getText(welcomeMessage);
    }

    /**
     * Clicks on the user profile link.
     *
     * @return ProfilePage instance
     */
    public Object clickUserProfile() {
        logger.info("Clicking user profile link");
        click(userProfileLink);
        return new ProfilePage(driver);
    }

    /**
     * Clicks on the logout button.
     *
     * @return LoginPage instance
     */
    public LoginPage logout() {
        logger.info("Clicking logout button");
        click(logoutButton);
        waitUtil.waitForPageLoad();
        return new LoginPage(driver);
    }

    /**
     * Clicks on the dashboard link.
     *
     * @return DashboardPage instance
     */
    public Object clickDashboard() {
        logger.info("Clicking dashboard link");
        click(dashboardLink);
        return new DashboardPage(driver);
    }

    /**
     * Clicks on the settings link.
     *
     * @return SettingsPage instance
     */
    public Object clickSettings() {
        logger.info("Clicking settings link");
        click(settingsLink);
        return new SettingsPage(driver);
    }

    /**
     * Clicks on the notifications icon.
     *
     * @return NotificationsPage instance
     */
    public Object clickNotifications() {
        logger.info("Clicking notifications icon");
        click(notificationsIcon);
        return new NotificationsPage(driver);
    }

    /**
     * Performs a search.
     *
     * @param searchTerm Search term
     * @return SearchResultsPage instance
     */
    public Object search(String searchTerm) {
        logger.info("Performing search for: {}", searchTerm);
        type(searchBox, searchTerm);
        click(searchButton);
        return new SearchResultsPage(driver);
    }

    /**
     * Verifies that the user is on the home page.
     *
     * @return true if on home page, false otherwise
     */
    public boolean isOnHomePage() {
        String currentUrl = getCurrentUrl();
        boolean urlCheck = currentUrl.contains("/home") || currentUrl.contains("/dashboard");
        boolean elementCheck = isElementDisplayed(welcomeMessage);
        logger.info("Verifying user is on home page: {}", (urlCheck && elementCheck));
        return urlCheck && elementCheck;
    }
}