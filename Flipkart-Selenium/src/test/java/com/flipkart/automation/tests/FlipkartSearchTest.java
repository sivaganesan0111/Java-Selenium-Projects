package com.flipkart.automation.tests;

import com.flipkart.automation.base.BaseTest;
import com.flipkart.automation.dataproviders.TestDataProvider;
import com.flipkart.automation.pages.FlipkartHomePage;
import com.flipkart.automation.pages.FlipkartProductPage;
import com.flipkart.automation.pages.FlipkartSearchResultsPage;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public class FlipkartSearchTest extends BaseTest {

    @Test(description = "TC02 - Verify product search functionality",
            dataProvider = "searchTerms", dataProviderClass = TestDataProvider.class,
            groups = {"smoke", "regression"})
    public void verifyProductSearch(String searchTerm, String expectedKeyword) {
        step("Search for '" + searchTerm + "'");
        FlipkartSearchResultsPage results = new FlipkartHomePage(driver()).open().searchFor(searchTerm);

        step("Verify the results belong to the search term");
        String heading = results.getResultHeading();
        Assert.assertTrue(heading.contains(searchTerm), "Search term missing from result heading: " + heading);
        List<String> names = results.getProductNames();
        Assert.assertTrue(names.stream().anyMatch(name -> name.toLowerCase().contains(expectedKeyword.toLowerCase())),
                "No product contains '" + expectedKeyword + "': " + names);
    }

    @Test(description = "TC03 - Search for a storage device and select the matching product",
            dataProvider = "storageDevices", dataProviderClass = TestDataProvider.class,
            groups = "regression")
    public void verifyStorageDeviceSelection(String searchTerm, String productName) {
        step("Search for '" + searchTerm + "'");
        FlipkartSearchResultsPage results = new FlipkartHomePage(driver()).open().searchFor(searchTerm);
        String listedName = results.getProductName(productName);

        step("Select '" + listedName + "'");
        FlipkartProductPage productPage = results.selectProductByName(productName);

        step("Verify the selected product opened");
        Assert.assertTrue(listedName.startsWith(productPage.getProductName()),
                "Opened '" + productPage.getProductName() + "' instead of '" + listedName + "'");
    }
}
