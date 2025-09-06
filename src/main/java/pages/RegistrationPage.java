package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utils.CaptchaUtil;
import utils.ConfigReader;

/**
 * Page Object for the registration page.
 * Contains all elements and actions related to the user registration functionality.
 */
public class RegistrationPage extends BasePage {
    private static final Logger logger = LogManager.getLogger(RegistrationPage.class);

    @FindBy(id = "username")
    private WebElement usernameInput;

    @FindBy(id = "email")
    private WebElement emailInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(id = "confirmPassword")
    private WebElement confirmPasswordInput;

    @FindBy(id = "registerButton")
    private WebElement registerButton;

    @FindBy(id = "cancelButton")
    private WebElement cancelButton;

    @FindBy(id = "termsCheckbox")
    private WebElement termsCheckbox;

    @FindBy(id = "captcha")
    private WebElement captchaInput;

    @FindBy(id = "captchaImage")
    private WebElement captchaImage;

    @FindBy(id = "successMessage")
    private WebElement successMessage;

    @FindBy(id = "errorMessage")
    private WebElement errorMessage;

    /**
     * Constructor for RegistrationPage.
     *
     * @param driver WebDriver instance
     */
    public RegistrationPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Navigates to the registration page.
     *
     * @return RegistrationPage instance for method chaining
     */
    public RegistrationPage navigateToRegistrationPage() {
        String registrationUrl = ConfigReader.getProperty("app.url") + "/register";
        logger.info("Navigating to registration page: {}", registrationUrl);
        navigateTo(registrationUrl);
        return this;
    }

    /**
     * Enters username in the username field.
     *
     * @param username Username to enter
     * @return RegistrationPage instance for method chaining
     */
    public RegistrationPage enterUsername(String username) {
        logger.info("Entering username: {}", username);
        type(usernameInput, username);
        return this;
    }

    /**
     * Enters email in the email field.
     *
     * @param email Email to enter
     * @return RegistrationPage instance for method chaining
     */
    public RegistrationPage enterEmail(String email) {
        logger.info("Entering email: {}", email);
        type(emailInput, email);
        return this;
    }

    /**
     * Enters password in the password field.
     *
     * @param password Password to enter
     * @return RegistrationPage instance for method chaining
     */
    public RegistrationPage enterPassword(String password) {
        logger.info("Entering password");
        type(passwordInput, password);
        return this;
    }

    /**
     * Enters confirm password in the confirm password field.
     *
     * @param confirmPassword Confirm password to enter
     * @return RegistrationPage instance for method chaining
     */
    public RegistrationPage enterConfirmPassword(String confirmPassword) {
        logger.info("Entering confirm password");
        type(confirmPasswordInput, confirmPassword);
        return this;
    }

    /**
     * Checks the terms and conditions checkbox.
     *
     * @return RegistrationPage instance for method chaining
     */
    public RegistrationPage checkTermsAndConditions() {
        logger.info("Checking terms and conditions checkbox");
        if (!isSelected(termsCheckbox)) {
            click(termsCheckbox);
        }
        return this;
    }

    /**
     * Backward-compatible alias for checkTermsAndConditions used by legacy code.
     */
    public RegistrationPage checkTerms() {
        return checkTermsAndConditions();
    }

    /**
     * Clicks the register button.
     *
     * @return RegistrationPage instance for method chaining
     */
    public RegistrationPage clickRegisterButton() {
        logger.info("Clicking register button");
        click(registerButton);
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
     * Handles captcha if present.
     *
     * @return RegistrationPage instance for method chaining
     */
    public RegistrationPage handleCaptcha() {
        if (isElementDisplayed(captchaImage)) {
            logger.info("Handling captcha");
            String captchaText = new CaptchaUtil(driver).recognizeCaptcha(captchaImage);
            logger.info("Recognized captcha text: {}", captchaText);
            type(captchaInput, captchaText);
        } else {
            logger.info("Captcha not displayed");
        }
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
     * Checks if the registration page is displayed.
     *
     * @return true if registration page is displayed, false otherwise
     */
    public boolean isRegistrationPageDisplayed() {
        boolean usernameDisplayed = isElementDisplayed(usernameInput);
        boolean emailDisplayed = isElementDisplayed(emailInput);
        boolean passwordDisplayed = isElementDisplayed(passwordInput);
        boolean registerButtonDisplayed = isElementDisplayed(registerButton);
        
        logger.info("Checking if registration page is displayed: {}", 
            (usernameDisplayed && emailDisplayed && passwordDisplayed && registerButtonDisplayed));
        
        return usernameDisplayed && emailDisplayed && passwordDisplayed && registerButtonDisplayed;
    }


    /**
     * Performs complete registration with provided credentials.
     *
     * @param username Username for registration
     * @param email Email for registration
     * @param password Password for registration
     * @param confirmPassword Confirm password for registration
     * @return RegistrationPage instance for method chaining
     */
    public RegistrationPage performRegistration(String username, String email, String password, String confirmPassword) {
        logger.info("Performing registration for user: {} with email: {}", username, email);
        enterUsername(username)
            .enterEmail(email)
            .enterPassword(password)
            .enterConfirmPassword(confirmPassword)
            .checkTermsAndConditions()
            .handleCaptcha()
            .clickRegisterButton();
        return this;
    }

    /**
     * Performs registration with provided details.
     *
     * @param username Username
     * @param email Email
     * @param password Password
     * @return RegistrationPage instance for method chaining
     */
    public RegistrationPage register(String username, String email, String password) {
        logger.info("Performing registration for username: {}, email: {}", username, email);
        enterUsername(username);
        enterEmail(email);
        enterPassword(password);
        enterConfirmPassword(password);
        checkTerms();
        handleCaptcha();
        return clickRegisterButton();
    }

    /**
     * Checks if registration was successful.
     *
     * @return true if registration was successful, false otherwise
     */
    public boolean isRegistrationSuccessful() {
        boolean successMessageDisplayed = isElementDisplayed(successMessage);
        boolean noErrorMessageDisplayed = !isElementDisplayed(errorMessage);
        logger.info("Checking if registration was successful: {}", (successMessageDisplayed && noErrorMessageDisplayed));
        return successMessageDisplayed && noErrorMessageDisplayed;
    }
}