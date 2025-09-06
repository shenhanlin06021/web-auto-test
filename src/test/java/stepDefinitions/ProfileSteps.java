package stepDefinitions;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.And;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.Assert;
import pages.ProfilePage;
import pages.LoginPage;
import hooks.TestContext;

/**
 * Step definitions for user profile functionality.
 */
public class ProfileSteps {
    private static final Logger logger = LogManager.getLogger(ProfileSteps.class);
    private final TestContext context;
    private ProfilePage profilePage;
    private LoginPage loginPage;

    /**
     * Constructor for ProfileSteps.
     * Initializes the test context and page objects.
     *
     * @param context Test context for sharing data between steps
     */
    public ProfileSteps(TestContext context) {
        this.context = context;
        this.profilePage = new ProfilePage(context.getDriver());
        this.loginPage = new LoginPage(context.getDriver());
    }

    @Given("user is logged in with username {string} and password {string}")
    public void userIsLoggedInWithUsernameAndPassword(String username, String password) {
        logger.info("Logging in with username: {}", username);
        loginPage.navigateToLoginPage();
        loginPage.performLogin(username, password);
        Assert.assertTrue("Login was not successful", loginPage.verifyLoginSuccess());
        context.setContextValue("username", username);
    }

    @Given("user is on profile page")
    public void userIsOnProfilePage() {
        logger.info("Navigating to profile page");
        profilePage.navigateToProfilePage();
        Assert.assertTrue("Failed to navigate to profile page", profilePage.isProfilePageDisplayed());
    }

    @When("user clicks on edit profile button")
    public void userClicksOnEditProfileButton() {
        logger.info("Clicking edit profile button");
        profilePage.clickEditProfileButton();
    }

    @When("user clicks on change password button")
    public void userClicksOnChangePasswordButton() {
        logger.info("Clicking change password button");
        profilePage.clickChangePasswordButton();
    }

    @When("user enters current password {string}")
    public void userEntersCurrentPassword(String currentPassword) {
        logger.info("Entering current password");
        profilePage.enterCurrentPassword(currentPassword);
    }

    @And("user enters new password {string}")
    public void userEntersNewPassword(String newPassword) {
        logger.info("Entering new password");
        profilePage.enterNewPassword(newPassword);
    }

    @And("user confirms new password {string}")
    public void userConfirmsNewPassword(String confirmPassword) {
        logger.info("Confirming new password");
        profilePage.enterConfirmNewPassword(confirmPassword);
    }

    @When("user clicks on save button")
    public void userClicksOnSaveButton() {
        logger.info("Clicking save button");
        profilePage.clickSaveButton();
    }

    @When("user clicks on cancel button")
    public void userClicksOnCancelButton() {
        logger.info("Clicking cancel button");
        profilePage.clickCancelButton();
    }

    @Then("user should see profile update success message")
    public void userShouldSeeProfileUpdateSuccessMessage() {
        logger.info("Verifying profile update success message");
        Assert.assertTrue("Profile update success message not displayed", 
                profilePage.isProfileUpdateSuccessful());
    }

    @Then("user should see password change success message")
    public void userShouldSeePasswordChangeSuccessMessage() {
        logger.info("Verifying password change success message");
        Assert.assertTrue("Password change success message not displayed", 
                profilePage.isPasswordChangeSuccessful());
    }

    @Then("user should see profile error message {string}")
    public void userShouldSeeProfileErrorMessage(String errorMessage) {
        logger.info("Verifying profile error message: {}", errorMessage);
        String actualError = profilePage.getErrorMessage();
        Assert.assertTrue("Expected profile error message not displayed", 
                actualError.contains(errorMessage));
    }

    @Then("user profile should display username {string}")
    public void userProfileShouldDisplayUsername(String username) {
        logger.info("Verifying profile username: {}", username);
        String actualUsername = profilePage.getUsername();
        Assert.assertEquals("Profile username does not match", username, actualUsername);
    }

    @Then("user profile should display email {string}")
    public void userProfileShouldDisplayEmail(String email) {
        logger.info("Verifying profile email: {}", email);
        String actualEmail = profilePage.getEmail();
        Assert.assertEquals("Profile email does not match", email, actualEmail);
    }
}