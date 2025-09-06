package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utils.ConfigReader;

/**
 * Page Object for the forgot password page.
 * Contains all elements and actions related to the forgot password functionality.
 */
public class ForgotPasswordPage extends BasePage {
    private static final Logger logger = LogManager.getLogger(ForgotPasswordPage.class);

    @FindBy(id = "email")
    private WebElement emailInput;

    @FindBy(id = "resetButton")
    private WebElement resetButton;

    @FindBy(id = "cancelButton")
    private WebElement cancelButton;

    @FindBy(id = "successMessage")
    private WebElement successMessage;

    @FindBy(id = "errorMessage")
    private WebElement errorMessage;

    @FindBy(id = "captcha")
    private WebElement captchaInput;

    @FindBy(id = "captchaImage")
    private WebElement captchaImage;

    /**
     * Constructor for ForgotPasswordPage.
     *
     * @param driver WebDriver instance
     */
    public ForgotPasswordPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Navigates to the forgot password page.
     *
     * @return ForgotPasswordPage instance for method chaining
     */
    public ForgotPasswordPage navigateToForgotPasswordPage() {
        String forgotPasswordUrl = ConfigReader.getProperty("app.url") + "/forgot-password";
        logger.info("Navigating to forgot password page: {}", forgotPasswordUrl);
        navigateTo(forgotPasswordUrl);
        return this;
    }

    /**
     * Enters email in the email field.
     *
     * @param email Email to enter
     * @return ForgotPasswordPage instance for method chaining
     */
    public ForgotPasswordPage enterEmail(String email) {
        logger.info("Entering email: {}", email);
        type(emailInput, email);
        return this;
    }

    /**
     * Clicks the reset button.
     *
     * @return ForgotPasswordPage instance for method chaining
     */
    public ForgotPasswordPage clickResetButton() {
        logger.info("Clicking reset button");
        click(resetButton);
        waitUtil.waitForPageLoad();
        return this;
    }

    /**
     * Clicks the cancel button.
     *
     * @return LoginPage instance
     */
    public LoginPage clickCancelButton() {
        logger.info("Clicking cancel button");
        click(cancelButton);
        waitUtil.waitForPageLoad();
        return new LoginPage(driver);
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
     * Handles captcha if present.
     *
     * @return ForgotPasswordPage instance for method chaining
     */
    public ForgotPasswordPage handleCaptcha() {
        if (isElementDisplayed(captchaImage)) {
            logger.info("Handling captcha");
            String captchaText = new utils.CaptchaUtil(driver).recognizeCaptcha(captchaImage);
            logger.info("Recognized captcha text: {}", captchaText);
            type(captchaInput, captchaText);
        } else {
            logger.info("Captcha not displayed");
        }
        return this;
    }

    /**
     * Performs password reset with provided email.
     *
     * @param email Email to reset password for
     * @return ForgotPasswordPage instance for method chaining
     */
    public ForgotPasswordPage resetPassword(String email) {
        logger.info("Performing password reset for email: {}", email);
        enterEmail(email);
        handleCaptcha();
        return clickResetButton();
    }

    /**
     * Checks if password reset was successful.
     *
     * @return true if password reset was successful, false otherwise
     */
    public boolean isResetSuccessful() {
        boolean successMessageDisplayed = isElementDisplayed(successMessage);
        boolean noErrorMessageDisplayed = !isElementDisplayed(errorMessage);
        logger.info("Checking if password reset was successful: {}", (successMessageDisplayed && noErrorMessageDisplayed));
        return successMessageDisplayed && noErrorMessageDisplayed;
    }
}