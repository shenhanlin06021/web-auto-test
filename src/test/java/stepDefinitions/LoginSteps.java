package stepDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.Assert;
import pages.HomePage;
import pages.LoginPage;
import hooks.TestContext;

/**
 * Step definitions for login functionality.
 */
public class LoginSteps {
    private static final Logger logger = LogManager.getLogger(LoginSteps.class);
    private final TestContext context;
    private LoginPage loginPage;
    private HomePage homePage;

    /**
     * Constructor for LoginSteps.
     * Initializes the test context and page objects.
     *
     * @param context Test context for sharing data between steps
     */
    public LoginSteps(TestContext context) {
        this.context = context;
        this.loginPage = new LoginPage(context.getDriver());
        this.homePage = new HomePage(context.getDriver());
    }

    @Given("user is on login page")
    public void userIsOnLoginPage() {
        logger.info("Navigating to login page");
        loginPage.navigateToLoginPage();
        Assert.assertTrue("Failed to navigate to login page", loginPage.isLoginPageDisplayed());
    }

    @When("user enters username {string}")
    public void userEntersUsername(String username) {
        logger.info("Entering username: {}", username);
        loginPage.enterUsername(username);
        // Store username in context for later use if needed
        context.setContext("username", username);
    }

    @And("user enters password {string}")
    public void userEntersPassword(String password) {
        logger.info("Entering password");
        loginPage.enterPassword(password);
    }

    @And("user clicks on login button")
    public void userClicksOnLoginButton() {
        logger.info("Clicking login button");
        loginPage.clickLogin();
    }

    @Then("user should be logged in successfully")
    public void userShouldBeLoggedInSuccessfully() {
        logger.info("Verifying successful login");
        Assert.assertTrue("Login was not successful", loginPage.checkLoginSuccess());
        Assert.assertTrue("Home page is not displayed after login", homePage.isOnHomePage());
        
        // Get the username from context to verify welcome message if needed
        String username = (String) context.getContextValue("username");
        if (username != null) {
            Assert.assertTrue("Welcome message does not contain username", 
                    homePage.getWelcomeMessage().contains(username));
        }
    }

    @Then("user should see error message {string}")
    public void userShouldSeeErrorMessage(String errorMessage) {
        logger.info("Verifying error message: {}", errorMessage);
        String actualError = loginPage.getErrorMessage();
        Assert.assertTrue("Expected error message not displayed", 
                actualError.contains(errorMessage));
    }

    @And("user selects remember me option")
    public void userSelectsRememberMeOption() {
        logger.info("Selecting 'Remember Me' option");
        loginPage.clickRememberMe();
    }

    @And("user enters captcha")
    public void userEntersCaptcha() {
        logger.info("Handling captcha");
        loginPage.handleCaptcha();
    }

    @When("user clicks on forgot password link")
    public void userClicksOnForgotPasswordLink() {
        logger.info("Clicking on 'Forgot Password' link");
        loginPage.clickForgotPasswordLink();
    }

    @When("user clicks on register link")
    public void userClicksOnRegisterLink() {
        logger.info("Clicking on 'Register' link");
        loginPage.clickRegisterLink();
    }

    @When("user performs login with username {string} and password {string}")
    public void userPerformsLoginWithUsernameAndPassword(String username, String password) {
        logger.info("Performing complete login with username: {}", username);
        loginPage.navigateToLoginPage();
        loginPage.performLogin(username, password);
        context.setContextValue("username", username);
    }
    
}
