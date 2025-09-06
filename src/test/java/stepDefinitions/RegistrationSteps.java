package stepDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.Assert;
import pages.RegistrationPage;
import pages.HomePage;
import hooks.TestContext;

/**
 * Step definitions for user registration functionality.
 */
public class RegistrationSteps {
    private static final Logger logger = LogManager.getLogger(RegistrationSteps.class);
    private final TestContext context;
    private RegistrationPage registrationPage;
    private HomePage homePage;

    /**
     * Constructor for RegistrationSteps.
     * Initializes the test context and page objects.
     *
     * @param context Test context for sharing data between steps
     */
    public RegistrationSteps(TestContext context) {
        this.context = context;
        this.registrationPage = new RegistrationPage(context.getDriver());
        this.homePage = new HomePage(context.getDriver());
    }

    @Given("user is on registration page")
    public void userIsOnRegistrationPage() {
        logger.info("Navigating to registration page");
        registrationPage.navigateToRegistrationPage();
        Assert.assertTrue("Failed to navigate to registration page", 
                registrationPage.isRegistrationPageDisplayed());
    }

    @When("user enters registration username {string}")
    public void userEntersRegistrationUsername(String username) {
        logger.info("Entering registration username: {}", username);
        registrationPage.enterUsername(username);
        context.setContextValue("username", username);
    }

    @And("user enters registration email {string}")
    public void userEntersRegistrationEmail(String email) {
        logger.info("Entering registration email: {}", email);
        registrationPage.enterEmail(email);
        context.setContextValue("email", email);
    }

    @And("user enters registration password {string}")
    public void userEntersRegistrationPassword(String password) {
        logger.info("Entering registration password");
        registrationPage.enterPassword(password);
    }

    @And("user confirms password {string}")
    public void userConfirmsPassword(String confirmPassword) {
        logger.info("Confirming registration password");
        registrationPage.enterConfirmPassword(confirmPassword);
    }

    @And("user accepts terms and conditions")
    public void userAcceptsTermsAndConditions() {
        logger.info("Accepting terms and conditions");
        registrationPage.checkTermsAndConditions();
    }

    @And("user enters registration captcha")
    public void userEntersRegistrationCaptcha() {
        logger.info("Handling registration captcha");
        registrationPage.handleCaptcha();
    }

    @When("user clicks on register button")
    public void userClicksOnRegisterButton() {
        logger.info("Clicking register button");
        registrationPage.clickRegisterButton();
    }

    @Then("user should be registered successfully")
    public void userShouldBeRegisteredSuccessfully() {
        logger.info("Verifying successful registration");
        Assert.assertTrue("Registration was not successful", 
                registrationPage.isRegistrationSuccessful());
    }

    @Then("user should see registration error message {string}")
    public void userShouldSeeRegistrationErrorMessage(String errorMessage) {
        logger.info("Verifying registration error message: {}", errorMessage);
        String actualError = registrationPage.getErrorMessage();
        Assert.assertTrue("Expected registration error message not displayed", 
                actualError.contains(errorMessage));
    }

    @When("user clicks on cancel registration button")
    public void userClicksOnCancelRegistrationButton() {
        logger.info("Clicking cancel registration button");
        registrationPage.clickCancelButton();
    }

    @When("user performs registration with username {string}, email {string}, and password {string}")
    public void userPerformsRegistrationWithUsernameEmailAndPassword(String username, String email, String password) {
        logger.info("Performing complete registration with username: {} and email: {}", username, email);
        registrationPage.navigateToRegistrationPage();
        registrationPage.performRegistration(username, email, password, password);
        context.setContextValue("username", username);
        context.setContextValue("email", email);
    }
}