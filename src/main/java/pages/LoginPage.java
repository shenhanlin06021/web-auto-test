package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import utils.CaptchaUtil;
import utils.ConfigReader;

/**
 * Page Object for the login page.
 * Contains all elements and actions related to the login functionality.
 */
public class LoginPage extends BasePage {
    private static final Logger logger = LogManager.getLogger(LoginPage.class);
    private CaptchaUtil captchaUtil;

    @FindBy(id = "username")
    private WebElement usernameInput;

    @FindBy(id = "password")
    private WebElement passwordInput;

    @FindBy(id = "loginBtn")
    private WebElement loginButton;

    @FindBy(id = "captcha")
    private WebElement captchaInput;

    @FindBy(id = "captchaImage")
    private WebElement captchaImage;

    @FindBy(id = "rememberMe")
    private WebElement rememberMeCheckbox;

    @FindBy(id = "forgotPassword")
    private WebElement forgotPasswordLink;

    @FindBy(id = "registerLink")
    private WebElement registerLink;

    @FindBy(id = "errorMessage")
    private WebElement errorMessage;

    @FindBy(id = "successMessage")
    private WebElement successMessage;

    /**
     * Constructor for LoginPage.
     *
     * @param driver WebDriver instance
     */
    public LoginPage(WebDriver driver) {
        super(driver);
        this.captchaUtil = new CaptchaUtil(driver);
    }

    /**
     * Navigates to the login page.
     *
     * @return LoginPage instance for method chaining
     */
    public LoginPage navigateToLoginPage() {
        String loginUrl = ConfigReader.getProperty("app.url") + "/login";
        logger.info("Navigating to login page: {}", loginUrl);
        navigateTo(loginUrl);
        return this;
    }

    /**
     * Enters username in the username field.
     *
     * @param username Username to enter
     * @return LoginPage instance for method chaining
     */
    public LoginPage enterUsername(String username) {
        logger.info("Entering username: {}", username);
        type(usernameInput, username);
        return this;
    }

    /**
     * Enters password in the password field.
     *
     * @param password Password to enter
     * @return LoginPage instance for method chaining
     */
    public LoginPage enterPassword(String password) {
        logger.info("Entering password");
        type(passwordInput, password);
        return this;
    }

    /**
     * Handles captcha if present.
     *
     * @return LoginPage instance for method chaining
     */
    public LoginPage handleCaptcha() {
        if (isElementDisplayed(captchaImage)) {
            logger.info("Handling captcha");
            String captchaText = captchaUtil.recognizeCaptcha(captchaImage);
            logger.info("Recognized captcha text: {}", captchaText);
            type(captchaInput, captchaText);
        } else {
            logger.info("Captcha not displayed");
        }
        return this;
    }

    /**
     * Clicks the login button.
     *
     * @return HomePage instance if login successful, LoginPage instance otherwise
     */
    public Object clickLogin() {
        logger.info("Clicking login button");
        click(loginButton);
        
        // Wait for page to load after login attempt
        waitUtil.waitForPageLoad();
        
        // Check if login was successful by checking URL or success message
        if (isLoginSuccessful()) {
            logger.info("Login successful");
            return new HomePage(driver); // Return HomePage instance
        } else {
            logger.warn("Login failed");
            return this; // Return LoginPage instance
        }
    }

    /**
     * Clicks the remember me checkbox.
     *
     * @return LoginPage instance for method chaining
     */
    public LoginPage clickRememberMe() {
        logger.info("Clicking 'Remember Me' checkbox");
        if (!rememberMeCheckbox.isSelected()) {
            click(rememberMeCheckbox);
        }
        return this;
    }

    /**
     * Clicks the forgot password link.
     *
     * @return ForgotPasswordPage instance
     */
    public Object clickForgotPasswordLink() {
        logger.info("Clicking 'Forgot Password' link");
        click(forgotPasswordLink);
        return new ForgotPasswordPage(driver);
    }

    /**
     * Clicks the register link.
     *
     * @return RegisterPage instance
     */
    public Object clickRegisterLink() {
        logger.info("Clicking 'Register' link");
        click(registerLink);
        return new RegisterPage(driver);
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
     * Performs login with provided credentials.
     *
     * @param username Username
     * @param password Password
     * @return HomePage instance if login successful, LoginPage instance otherwise
     */
    public Object performLogin(String username, String password) {
        logger.info("Performing login with username: {}", username);
        enterUsername(username);
        enterPassword(password);
        handleCaptcha();
        return clickLogin();
    }

    /**
     * Checks if login was successful.
     *
     * @return true if login was successful, false otherwise
     */
    /**
     * Checks if login was successful.
     *
     * @return true if login was successful, false otherwise
     */
    public boolean checkLoginSuccess() {
        return isLoginSuccessful();
    }

    /**
     * Checks if the login page is displayed.
     *
     * @return true if login page is displayed, false otherwise
     */
    public boolean isLoginPageDisplayed() {
        boolean usernameDisplayed = isElementDisplayed(usernameInput);
        boolean passwordDisplayed = isElementDisplayed(passwordInput);
        boolean loginButtonDisplayed = isElementDisplayed(loginButton);
        
        logger.info("Checking if login page is displayed: {}", 
            (usernameDisplayed && passwordDisplayed && loginButtonDisplayed));
        
        return usernameDisplayed && passwordDisplayed && loginButtonDisplayed;
    }

    /**
     * Verifies if login was successful.
     *
     * @return true if login was successful, false otherwise
     */
    public boolean verifyLoginSuccess() {
        return isLoginSuccessful();
    }

    private boolean isLoginSuccessful() {
        // Check if we're redirected to home page or dashboard
        String currentUrl = getCurrentUrl();
        boolean urlCheck = currentUrl.contains("/home") || currentUrl.contains("/dashboard");
        
        // Check if success message is displayed
        boolean messageCheck = isElementDisplayed(successMessage);
        
        // Check if error message is not displayed
        boolean noErrorCheck = !isElementDisplayed(errorMessage);
        
        return (urlCheck || messageCheck) && noErrorCheck;
    }
}
