package stepDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.Assert;
import pages.ForgotPasswordPage;
import hooks.TestContext;

/**
 * Step definitions for forgot password functionality.
 */
public class ForgotPasswordSteps {
    private static final Logger logger = LogManager.getLogger(ForgotPasswordSteps.class);
    private final TestContext context;
    private ForgotPasswordPage forgotPasswordPage;

    /**
     * Constructor for ForgotPasswordSteps.
     * Initializes the test context and page objects.
     *
     * @param context Test context for sharing data between steps
     */
    public ForgotPasswordSteps(TestContext context) {
        this.context = context;
        this.forgotPasswordPage = new ForgotPasswordPage(context.getDriver());
    }

    @Given("user is on forgot password page")
    public void userIsOnForgotPasswordPage() {
        logger.info("Navigating to forgot password page");
        forgotPasswordPage.navigateToForgotPasswordPage();
        Assert.assertTrue("Failed to navigate to forgot password page", 
                forgotPasswordPage.isResetSuccessful());
    }

    @When("user enters email {string} for password reset")
    public void userEntersEmailForPasswordReset(String email) {
        logger.info("Entering email for password reset: {}", email);
        forgotPasswordPage.enterEmail(email);
        context.setContext("email", email);
    }

    @And("user enters forgot password captcha")
    public void userEntersForgotPasswordCaptcha() {
        logger.info("Handling forgot password captcha");
        forgotPasswordPage.handleCaptcha();
    }

    @When("user clicks on reset password button")
    public void userClicksOnResetPasswordButton() {
        logger.info("Clicking reset password button");
        forgotPasswordPage.clickResetButton();
    }

    @Then("user should see password reset confirmation message")
    public void userShouldSeePasswordResetConfirmationMessage() {
        logger.info("Verifying password reset confirmation message");
        Assert.assertTrue("Password reset confirmation message not displayed", 
                forgotPasswordPage.isResetSuccessful());
    }

    @Then("user should see password reset error message {string}")
    public void userShouldSeePasswordResetErrorMessage(String errorMessage) {
        logger.info("Verifying password reset error message: {}", errorMessage);
        String actualError = forgotPasswordPage.getErrorMessage();
        Assert.assertTrue("Expected password reset error message not displayed", 
                actualError.contains(errorMessage));
    }

    @When("user clicks on cancel password reset button")
    public void userClicksOnCancelPasswordResetButton() {
        logger.info("Clicking cancel password reset button");
        forgotPasswordPage.clickCancelButton();
    }

    @When("user performs password reset with email {string}")
    public void userPerformsPasswordResetWithEmail(String email) {
        logger.info("Performing complete password reset with email: {}", email);
        forgotPasswordPage.navigateToForgotPasswordPage();
        forgotPasswordPage.enterEmail(email);
        context.setContext("email", email);
    }
}