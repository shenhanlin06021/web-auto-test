package stepDefinitions;

import hooks.Hooks;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import io.cucumber.java.en.Then;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.Assert;
import pages.GooglePage;
import hooks.TestContext;
import utils.DataProviderUtil;
import utils.ScreenshotUtil;

import java.util.List;
import java.util.Map;

/**
 * Step definitions for Google search scenario using JSON data.
 */
public class GoogleSearchSteps {
    private static final Logger logger = LogManager.getLogger(GoogleSearchSteps.class);
    private final TestContext context;
    private final GooglePage googlePage;

    public GoogleSearchSteps(TestContext context) {
        this.context = context;
        this.googlePage = new GooglePage(context.getDriver());
    }

    @Given("user is on Google home page")
    public void userIsOnGoogleHomePage() {
        logger.info("Opening Google home page");
        googlePage.openHomePage();
    }

    @When("user searches Google with query from json file {string} for index {int}")
    public void userSearchesGoogleWithQueryFromJsonFileForIndex(String jsonFile, Integer index) {
        logger.info("Reading query from JSON file: {} at index {}", jsonFile, index);
        List<Map<String, Object>> data = DataProviderUtil.readJSONAsList(jsonFile);
        Assert.assertNotNull("JSON data should not be null", data);
        Assert.assertTrue("JSON data should have at least one record", !data.isEmpty());
        Assert.assertTrue("Index out of range", index >= 0 && index < data.size());

        Object queryObj = data.get(index).getOrDefault("query", "");
        String query = String.valueOf(queryObj);
        logger.info("Performing search with query: {}", query);
        googlePage.search(query);
        context.setContextValue("google.query", query);
    }

    @Then("Google results should contain keyword from json")
    public void googleResultsShouldContainKeywordFromJson() {
        String query = (String) context.getContextValue("google.query");
        Assert.assertNotNull("Query should be stored in context", query);
        Assert.assertTrue("No results returned from Google", googlePage.hasResults());
        String top = googlePage.getTopResultText().toLowerCase();
        Assert.assertTrue("Top result should contain query keyword", top.contains(query.toLowerCase()));
    }
}