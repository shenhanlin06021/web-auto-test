package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utils.ConfigReader;

import java.util.List;

/**
 * Page Object for the notifications page.
 * Contains all elements and actions related to the notifications functionality.
 */
public class NotificationsPage extends BasePage {
    private static final Logger logger = LogManager.getLogger(NotificationsPage.class);

    @FindBy(id = "notificationsTitle")
    private WebElement notificationsTitle;

    @FindBy(className = "notification-item")
    private List<WebElement> notificationItems;

    @FindBy(id = "markAllReadButton")
    private WebElement markAllReadButton;

    @FindBy(id = "clearAllButton")
    private WebElement clearAllButton;

    @FindBy(id = "filterDropdown")
    private WebElement filterDropdown;

    @FindBy(className = "filter-option")
    private List<WebElement> filterOptions;

    @FindBy(id = "noNotificationsMessage")
    private WebElement noNotificationsMessage;

    @FindBy(className = "notification-unread")
    private List<WebElement> unreadNotifications;

    /**
     * Constructor for NotificationsPage.
     *
     * @param driver WebDriver instance
     */
    public NotificationsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Navigates to the notifications page.
     *
     * @return NotificationsPage instance for method chaining
     */
    public NotificationsPage navigateToNotificationsPage() {
        String notificationsUrl = ConfigReader.getProperty("app.url") + "/notifications";
        logger.info("Navigating to notifications page: {}", notificationsUrl);
        navigateTo(notificationsUrl);
        return this;
    }

    /**
     * Gets the notifications title text.
     *
     * @return Notifications title text
     */
    public String getNotificationsTitle() {
        logger.info("Getting notifications title");
        waitUtil.waitForElementVisible(notificationsTitle);
        return getText(notificationsTitle);
    }

    /**
     * Gets the number of notification items.
     *
     * @return Number of notification items
     */
    public int getNotificationCount() {
        logger.info("Getting notification count");
        return notificationItems.size();
    }

    /**
     * Gets the number of unread notifications.
     *
     * @return Number of unread notifications
     */
    public int getUnreadNotificationCount() {
        logger.info("Getting unread notification count");
        return unreadNotifications.size();
    }

    /**
     * Clicks the mark all read button.
     *
     * @return NotificationsPage instance for method chaining
     */
    public NotificationsPage clickMarkAllRead() {
        logger.info("Clicking mark all read button");
        click(markAllReadButton);
        waitUtil.waitForPageLoad();
        return this;
    }

    /**
     * Clicks the clear all button.
     *
     * @return NotificationsPage instance for method chaining
     */
    public NotificationsPage clickClearAll() {
        logger.info("Clicking clear all button");
        click(clearAllButton);
        waitUtil.waitForPageLoad();
        return this;
    }

    /**
     * Opens the filter dropdown.
     *
     * @return NotificationsPage instance for method chaining
     */
    public NotificationsPage openFilterDropdown() {
        logger.info("Opening filter dropdown");
        click(filterDropdown);
        waitUtil.waitForElementsVisible(filterOptions);
        return this;
    }

    /**
     * Selects a filter option.
     *
     * @param filterOption Filter option to select
     * @return NotificationsPage instance for method chaining
     */
    public NotificationsPage selectFilterOption(String filterOption) {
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
     * Clicks a notification by index.
     *
     * @param index Notification index (0-based)
     * @return NotificationsPage instance for method chaining
     */
    public NotificationsPage clickNotification(int index) {
        if (index >= 0 && index < notificationItems.size()) {
            logger.info("Clicking notification at index: {}", index);
            click(notificationItems.get(index));
            waitUtil.waitForPageLoad();
            return this;
        }
        logger.warn("Notification index out of bounds: {}", index);
        return this;
    }

    /**
     * Gets the text of a notification by index.
     *
     * @param index Notification index (0-based)
     * @return Notification text or empty string if index is out of bounds
     */
    public String getNotificationText(int index) {
        if (index >= 0 && index < notificationItems.size()) {
            String notificationText = getText(notificationItems.get(index));
            logger.info("Getting text from notification at index {}: {}", index, notificationText);
            return notificationText;
        }
        logger.warn("Notification index out of bounds: {}", index);
        return "";
    }

    /**
     * Checks if there are no notifications.
     *
     * @return true if there are no notifications, false otherwise
     */
    public boolean hasNoNotifications() {
        boolean noNotifications = isElementDisplayed(noNotificationsMessage);
        logger.info("Checking if there are no notifications: {}", noNotifications);
        return noNotifications;
    }

    /**
     * Checks if all notifications are read.
     *
     * @return true if all notifications are read, false otherwise
     */
    public boolean areAllNotificationsRead() {
        boolean allRead = unreadNotifications.isEmpty();
        logger.info("Checking if all notifications are read: {}", allRead);
        return allRead;
    }
}