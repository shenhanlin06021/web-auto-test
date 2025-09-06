package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

/**
 * Page Object for the registration page.
 * Contains all elements and actions related to user registration.
 */
public class RegisterPage extends BasePage {
    private static final Logger logger = LogManager.getLogger(RegisterPage.class);

    @FindBy(id = "username")
    private WebElement usernameField;

    @FindBy(id = "email")
    private WebElement emailField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(id = "confirmPassword")
    private WebElement confirmPasswordField;

    @FindBy(id = "registerButton")
    private WebElement registerButton;

    @FindBy(id = "cancelButton")
    private WebElement cancelButton;

    @FindBy(id = "errorMessage")
    private WebElement errorMessage;

    @FindBy(id = "termsCheckbox")
    private WebElement termsCheckbox;

    /**
     * Constructor for RegisterPage.
     *
     * @param driver WebDriver instance
     */
    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Enters username in the username field.
     *
     * @param username Username to enter
     * @return RegisterPage instance for method chaining
     */
    public RegisterPage enterUsername(String username) {
        logger.info("Entering username: {}", username);
        type(usernameField, username);
        return this;
    }

    /**
     * Enters email in the email field.
     *
     * @param email Email to enter
     * @return RegisterPage instance for method chaining
     */
    public RegisterPage enterEmail(String email) {
        logger.info("Entering email: {}", email);
        type(emailField, email);
        return this;
    }

    /**
     * Enters password in the password field.
     *
     * @param password Password to enter
     * @return RegisterPage instance for method chaining
     */
    public RegisterPage enterPassword(String password) {
        logger.info("Entering password");
        type(passwordField, password);
        return this;
    }

    /**
     * Enters confirmation password in the confirm password field.
     *
     * @param confirmPassword Confirmation password to enter
     * @return RegisterPage instance for method chaining
     */
    public RegisterPage enterConfirmPassword(String confirmPassword) {
        logger.info("Entering confirmation password");
        type(confirmPasswordField, confirmPassword);
        return this;
    }

    /**
     * Accepts the terms and conditions by checking the checkbox.
     *
     * @return RegisterPage instance for method chaining
     */
    public RegisterPage acceptTerms() {
        logger.info("Accepting terms and conditions");
        if (!isSelected(termsCheckbox)) {
            click(termsCheckbox);
        }
        return this;
    }

    /**
     * Clicks the register button.
     *
     * @return HomePage instance if registration is successful
     */
    public Object clickRegister() {
        logger.info("Clicking register button");
        click(registerButton);
        waitUtil.waitForPageLoad();
        
        if (isElementDisplayed(errorMessage)) {
            return this;
        }
        return new HomePage(driver);
    }

    /**
     * Clicks the cancel button.
     *
     * @return LoginPage instance
     */
    public LoginPage clickCancel() {
        logger.info("Clicking cancel button");
        click(cancelButton);
        return new LoginPage(driver);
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
     * Registers a new user with the provided details.
     *
     * @param username Username
     * @param email Email
     * @param password Password
     * @return HomePage instance if registration is successful, RegisterPage otherwise
     */
    public Object register(String username, String email, String password) {
        logger.info("Registering new user: {}, {}", username, email);
        enterUsername(username);
        enterEmail(email);
        enterPassword(password);
        enterConfirmPassword(password);
        acceptTerms();
        return clickRegister();
    }
}