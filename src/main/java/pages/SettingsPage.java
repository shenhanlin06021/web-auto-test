package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utils.ConfigReader;

import java.util.List;

/**
 * Page Object for the settings page.
 * Contains all elements and actions related to the settings functionality.
 */
public class SettingsPage extends BasePage {
    private static final Logger logger = LogManager.getLogger(SettingsPage.class);

    @FindBy(id = "settingsTitle")
    private WebElement settingsTitle;

    @FindBy(id = "generalTab")
    private WebElement generalTab;

    @FindBy(id = "securityTab")
    private WebElement securityTab;

    @FindBy(id = "notificationsTab")
    private WebElement notificationsTab;

    @FindBy(id = "themeDropdown")
    private WebElement themeDropdown;

    @FindBy(id = "languageDropdown")
    private WebElement languageDropdown;

    @FindBy(id = "saveButton")
    private WebElement saveButton;

    @FindBy(id = "resetButton")
    private WebElement resetButton;

    @FindBy(id = "successMessage")
    private WebElement successMessage;

    @FindBy(id = "errorMessage")
    private WebElement errorMessage;

    @FindBy(id = "darkModeToggle")
    private WebElement darkModeToggle;

    @FindBy(className = "setting-option")
    private List<WebElement> settingOptions;

    /**
     * Constructor for SettingsPage.
     *
     * @param driver WebDriver instance
     */
    public SettingsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Navigates to the settings page.
     *
     * @return SettingsPage instance for method chaining
     */
    public SettingsPage navigateToSettingsPage() {
        String settingsUrl = ConfigReader.getProperty("app.url") + "/settings";
        logger.info("Navigating to settings page: {}", settingsUrl);
        navigateTo(settingsUrl);
        return this;
    }

    /**
     * Clicks the general tab.
     *
     * @return SettingsPage instance for method chaining
     */
    public SettingsPage clickGeneralTab() {
        logger.info("Clicking general tab");
        click(generalTab);
        return this;
    }

    /**
     * Clicks the security tab.
     *
     * @return SettingsPage instance for method chaining
     */
    public SettingsPage clickSecurityTab() {
        logger.info("Clicking security tab");
        click(securityTab);
        return this;
    }

    /**
     * Clicks the notifications tab.
     *
     * @return SettingsPage instance for method chaining
     */
    public SettingsPage clickNotificationsTab() {
        logger.info("Clicking notifications tab");
        click(notificationsTab);
        return this;
    }

    /**
     * Selects a theme.
     *
     * @param theme Theme to select
     * @return SettingsPage instance for method chaining
     */
    public SettingsPage selectTheme(String theme) {
        logger.info("Selecting theme: {}", theme);
        selectByVisibleText(themeDropdown, theme);
        return this;
    }

    /**
     * Selects a language.
     *
     * @param language Language to select
     * @return SettingsPage instance for method chaining
     */
    public SettingsPage selectLanguage(String language) {
        logger.info("Selecting language: {}", language);
        selectByVisibleText(languageDropdown, language);
        return this;
    }

    /**
     * Toggles dark mode.
     *
     * @param enable true to enable dark mode, false to disable
     * @return SettingsPage instance for method chaining
     */
    public SettingsPage toggleDarkMode(boolean enable) {
        logger.info("Toggling dark mode: {}", enable);
        boolean isSelected = isSelected(darkModeToggle);
        if (enable != isSelected) {
            click(darkModeToggle);
        }
        return this;
    }

    /**
     * Clicks the save button.
     *
     * @return SettingsPage instance for method chaining
     */
    public SettingsPage clickSave() {
        logger.info("Clicking save button");
        click(saveButton);
        waitUtil.waitForPageLoad();
        return this;
    }

    /**
     * Clicks the reset button.
     *
     * @return SettingsPage instance for method chaining
     */
    public SettingsPage clickReset() {
        logger.info("Clicking reset button");
        click(resetButton);
        waitUtil.waitForPageLoad();
        return this;
    }

    /**
     * Gets the success message text if present.
     *
     * @return Success message text or empty string if not present
     */
    public String getSuccessMessage() {
        if (isElementDisplayed(successMessage)) {
            String message = getText(successMessage);
            logger.info("Success message displayed: {}", message);
            return message;
        }
        return "";
    }

    /**
     * Gets the error message text if present.
     *
     * @return Error message text or empty string if not present
     */
    public String getErrorMessage() {
        if (isElementDisplayed(errorMessage)) {
            String message = getText(errorMessage);
            logger.info("Error message displayed: {}", message);
            return message;
        }
        return "";
    }

    /**
     * Checks if settings update was successful.
     *
     * @return true if settings update was successful, false otherwise
     */
    public boolean isSettingsUpdateSuccessful() {
        boolean successMessageDisplayed = isElementDisplayed(successMessage);
        boolean noErrorMessageDisplayed = !isElementDisplayed(errorMessage);
        logger.info("Checking if settings update was successful: {}", (successMessageDisplayed && noErrorMessageDisplayed));
        return successMessageDisplayed && noErrorMessageDisplayed;
    }

    /**
     * Gets the current selected theme.
     *
     * @return Current selected theme
     */
    public String getCurrentTheme() {
        logger.info("Getting current theme");
        return getSelectedOption(themeDropdown);
    }

    /**
     * Gets the current selected language.
     *
     * @return Current selected language
     */
    public String getCurrentLanguage() {
        logger.info("Getting current language");
        return getSelectedOption(languageDropdown);
    }

    /**
     * Checks if dark mode is enabled.
     *
     * @return true if dark mode is enabled, false otherwise
     */
    public boolean isDarkModeEnabled() {
        boolean enabled = isSelected(darkModeToggle);
        logger.info("Checking if dark mode is enabled: {}", enabled);
        return enabled;
    }
}