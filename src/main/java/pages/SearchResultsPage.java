package pages;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

/**
 * Page Object for the search results page.
 * Contains all elements and actions related to the search results functionality.
 */
public class SearchResultsPage extends BasePage {
    private static final Logger logger = LogManager.getLogger(SearchResultsPage.class);

    @FindBy(id = "searchResultsTitle")
    private WebElement searchResultsTitle;

    @FindBy(id = "searchQuery")
    private WebElement searchQueryDisplay;

    @FindBy(className = "search-result-item")
    private List<WebElement> searchResultItems;

    @FindBy(id = "sortDropdown")
    private WebElement sortDropdown;

    @FindBy(id = "filterButton")
    private WebElement filterButton;

    @FindBy(id = "paginationNext")
    private WebElement paginationNextButton;

    @FindBy(id = "paginationPrev")
    private WebElement paginationPrevButton;

    @FindBy(className = "page-number")
    private List<WebElement> pageNumbers;

    @FindBy(id = "noResultsMessage")
    private WebElement noResultsMessage;

    @FindBy(id = "resultCount")
    private WebElement resultCount;

    /**
     * Constructor for SearchResultsPage.
     *
     * @param driver WebDriver instance
     */
    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Gets the search results title text.
     *
     * @return Search results title text
     */
    public String getSearchResultsTitle() {
        logger.info("Getting search results title");
        waitUtil.waitForElementVisible(searchResultsTitle);
        return getText(searchResultsTitle);
    }

    /**
     * Gets the search query text displayed on the page.
     *
     * @return Search query text
     */
    public String getSearchQueryText() {
        logger.info("Getting search query text");
        return getText(searchQueryDisplay);
    }

    /**
     * Gets the number of search result items.
     *
     * @return Number of search result items
     */
    public int getResultCount() {
        logger.info("Getting result count");
        return searchResultItems.size();
    }

    /**
     * Gets the result count text displayed on the page.
     *
     * @return Result count text
     */
    public String getResultCountText() {
        logger.info("Getting result count text");
        return getText(resultCount);
    }

    /**
     * Selects a sort option.
     *
     * @param sortOption Sort option to select
     * @return SearchResultsPage instance for method chaining
     */
    public SearchResultsPage selectSortOption(String sortOption) {
        logger.info("Selecting sort option: {}", sortOption);
        selectByVisibleText(sortDropdown, sortOption);
        waitUtil.waitForPageLoad();
        return this;
    }

    /**
     * Clicks the filter button.
     *
     * @return SearchResultsPage instance for method chaining
     */
    public SearchResultsPage clickFilterButton() {
        logger.info("Clicking filter button");
        click(filterButton);
        return this;
    }

    /**
     * Clicks the next page button.
     *
     * @return SearchResultsPage instance for method chaining
     */
    public SearchResultsPage clickNextPage() {
        if (isElementEnabled(paginationNextButton)) {
            logger.info("Clicking next page button");
            click(paginationNextButton);
            waitUtil.waitForPageLoad();
        } else {
            logger.info("Next page button is disabled");
        }
        return this;
    }

    /**
     * Clicks the previous page button.
     *
     * @return SearchResultsPage instance for method chaining
     */
    public SearchResultsPage clickPreviousPage() {
        if (isElementEnabled(paginationPrevButton)) {
            logger.info("Clicking previous page button");
            click(paginationPrevButton);
            waitUtil.waitForPageLoad();
        } else {
            logger.info("Previous page button is disabled");
        }
        return this;
    }

    /**
     * Clicks a specific page number.
     *
     * @param pageNumber Page number to click
     * @return SearchResultsPage instance for method chaining
     */
    public SearchResultsPage clickPageNumber(int pageNumber) {
        logger.info("Clicking page number: {}", pageNumber);
        for (WebElement page : pageNumbers) {
            if (getText(page).equals(String.valueOf(pageNumber))) {
                click(page);
                waitUtil.waitForPageLoad();
                logger.info("Clicked page number: {}", pageNumber);
                break;
            }
        }
        return this;
    }

    /**
     * Clicks a search result item by index.
     *
     * @param index Search result item index (0-based)
     * @return SearchResultsPage instance for method chaining
     */
    public Object clickSearchResult(int index) {
        if (index >= 0 && index < searchResultItems.size()) {
            logger.info("Clicking search result at index: {}", index);
            click(searchResultItems.get(index));
            waitUtil.waitForPageLoad();
            // Return appropriate page object based on the result type
            // This is a simplified implementation and would need to be adjusted based on actual application behavior
            return this;
        }
        logger.warn("Search result index out of bounds: {}", index);
        return this;
    }

    /**
     * Gets the text of a search result item by index.
     *
     * @param index Search result item index (0-based)
     * @return Search result item text or empty string if index is out of bounds
     */
    public String getSearchResultText(int index) {
        if (index >= 0 && index < searchResultItems.size()) {
            String resultText = getText(searchResultItems.get(index));
            logger.info("Getting text from search result at index {}: {}", index, resultText);
            return resultText;
        }
        logger.warn("Search result index out of bounds: {}", index);
        return "";
    }

    /**
     * Checks if there are no search results.
     *
     * @return true if there are no search results, false otherwise
     */
    public boolean hasNoResults() {
        boolean noResults = isElementDisplayed(noResultsMessage);
        logger.info("Checking if there are no search results: {}", noResults);
        return noResults;
    }

    /**
     * Checks if the search results page is loaded.
     *
     * @return true if search results page is loaded, false otherwise
     */
    public boolean isSearchResultsPageLoaded() {
        boolean titleDisplayed = isElementDisplayed(searchResultsTitle);
        boolean queryDisplayed = isElementDisplayed(searchQueryDisplay);
        logger.info("Checking if search results page is loaded: {}", (titleDisplayed && queryDisplayed));
        return titleDisplayed && queryDisplayed;
    }
}