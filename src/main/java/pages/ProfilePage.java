package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utils.ConfigReader;

/**
 * Page Object for the user profile page.
 * Contains all elements and actions related to the user profile functionality.
 */
public class ProfilePage extends BasePage {
    private static final Logger logger = LogManager.getLogger(ProfilePage.class);

    @FindBy(id = "profileUsername")
    private WebElement usernameField;

    @FindBy(id = "profileEmail")
    private WebElement emailField;

    @FindBy(id = "editProfileButton")
    private WebElement editProfileButton;

    @FindBy(id = "changePasswordButton")
    private WebElement changePasswordButton;

    @FindBy(id = "saveButton")
    private WebElement saveButton;

    @FindBy(id = "cancelButton")
    private WebElement cancelButton;

    @FindBy(id = "currentPassword")
    private WebElement currentPasswordInput;

    @FindBy(id = "newPassword")
    private WebElement newPasswordInput;

    @FindBy(id = "confirmNewPassword")
    private WebElement confirmNewPasswordInput;

    @FindBy(id = "successMessage")
    private WebElement successMessage;

    @FindBy(id = "errorMessage")
    private WebElement errorMessage;

    /**
     * Constructor for ProfilePage.
     *
     * @param driver WebDriver instance
     */
    public ProfilePage(WebDriver driver) {
        super(driver);
    }

    /**
     * Gets the username from the profile page.
     *
     * @return Username text
     */
    public String getUsername() {
        logger.info("Getting username from profile page");
        waitUtil.waitForElementVisible(usernameField);
        return getText(usernameField);
    }

    /**
     * Gets the email from the profile page.
     *
     * @return Email text
     */
    public String getEmail() {
        logger.info("Getting email from profile page");
        waitUtil.waitForElementVisible(emailField);
        return getText(emailField);
    }

    /**
     * Clicks the edit profile button.
     *
     * @return ProfilePage instance for method chaining
     */
    public ProfilePage clickEditProfileButton() {
        logger.info("Clicking edit profile button");
        click(editProfileButton);
        waitUtil.waitForElementClickable(saveButton);
        return this;
    }

    /**
     * Clicks the change password button.
     *
     * @return ProfilePage instance for method chaining
     */
    public ProfilePage clickChangePasswordButton() {
        logger.info("Clicking change password button");
        click(changePasswordButton);
        waitUtil.waitForElementVisible(currentPasswordInput);
        return this;
    }

    /**
     * Enters the current password.
     *
     * @param currentPassword Current password
     * @return ProfilePage instance for method chaining
     */
    public ProfilePage enterCurrentPassword(String currentPassword) {
        logger.info("Entering current password");
        type(currentPasswordInput, currentPassword);
        return this;
    }

    /**
     * Enters the new password.
     *
     * @param newPassword New password
     * @return ProfilePage instance for method chaining
     */
    public ProfilePage enterNewPassword(String newPassword) {
        logger.info("Entering new password");
        type(newPasswordInput, newPassword);
        return this;
    }

    /**
     * Enters the confirm new password.
     *
     * @param confirmPassword Confirm new password
     * @return ProfilePage instance for method chaining
     */
    public ProfilePage enterConfirmNewPassword(String confirmPassword) {
        logger.info("Entering confirm new password");
        type(confirmNewPasswordInput, confirmPassword);
        return this;
    }

    /**
     * Navigates to the profile page.
     *
     * @return ProfilePage instance for method chaining
     */
    public ProfilePage navigateToProfilePage() {
        logger.info("Navigating to profile page");
        String profileUrl = utils.ConfigReader.getProperty("app.url") + "/profile";
        navigateTo(profileUrl);
        return this;
    }

    /**
     * Checks if the profile page is displayed.
     *
     * @return true if profile page is displayed, false otherwise
     */
    public boolean isProfilePageDisplayed() {
        boolean usernameDisplayed = isElementDisplayed(usernameField);
        boolean emailDisplayed = isElementDisplayed(emailField);
        boolean editButtonDisplayed = isElementDisplayed(editProfileButton);
        
        logger.info("Checking if profile page is displayed: {}", 
            (usernameDisplayed && emailDisplayed && editButtonDisplayed));
        
        return usernameDisplayed && emailDisplayed && editButtonDisplayed;
    }

    /**
     * Clicks the save button.
     *
     * @return ProfilePage instance for method chaining
     */
    public ProfilePage clickSaveButton() {
        logger.info("Clicking save button");
        click(saveButton);
        waitUtil.waitForPageLoad();
        return this;
    }

    /**
     * Clicks the cancel button.
     *
     * @return ProfilePage instance for method chaining
     */
    public ProfilePage clickCancelButton() {
        logger.info("Clicking cancel button");
        click(cancelButton);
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
     * Checks if profile update was successful.
     *
     * @return true if profile update was successful, false otherwise
     */
    public boolean isProfileUpdateSuccessful() {
        boolean successMessageDisplayed = isElementDisplayed(successMessage);
        boolean noErrorMessageDisplayed = !isElementDisplayed(errorMessage);
        logger.info("Checking if profile update was successful: {}", (successMessageDisplayed && noErrorMessageDisplayed));
        return successMessageDisplayed && noErrorMessageDisplayed;
    }

    /**
     * Checks if password change was successful.
     *
     * @return true if password change was successful, false otherwise
     */
    public boolean isPasswordChangeSuccessful() {
        boolean successMessageDisplayed = isElementDisplayed(successMessage);
        boolean noErrorMessageDisplayed = !isElementDisplayed(errorMessage);
        logger.info("Checking if password change was successful: {}", (successMessageDisplayed && noErrorMessageDisplayed));
        return successMessageDisplayed && noErrorMessageDisplayed;
    }
}