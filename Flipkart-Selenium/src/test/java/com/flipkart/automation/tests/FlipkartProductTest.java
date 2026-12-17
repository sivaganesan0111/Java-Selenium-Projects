package com.flipkart.automation.tests;

import com.flipkart.automation.base.BaseTest;
import com.flipkart.automation.config.ConfigReader;
import com.flipkart.automation.pages.FlipkartHomePage;
import com.flipkart.automation.pages.FlipkartProductPage;
import com.flipkart.automation.pages.FlipkartSearchResultsPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class FlipkartProductTest extends BaseTest {

    @Test(description = "TC04 - Verify product name and price", groups = "regression")
    public void verifyProductNameAndPrice() {
        String productName = ConfigReader.get("product.name");

        step("Search for the configured product and note its listed name and price");
        FlipkartSearchResultsPage results = new FlipkartHomePage(driver()).open()
                .searchFor(ConfigReader.get("product.searchTerm"));
        String listedName = results.getProductName(productName);
        int listedPrice = results.getProductPrice(productName);

        step("Open the product page");
        FlipkartProductPage productPage = results.selectProductByName(productName);

        step("Verify name, price (listed at Rs. " + listedPrice + ") and availability");
        Assert.assertTrue(listedName.startsWith(productPage.getProductName()),
                "Product page shows '" + productPage.getProductName() + "' instead of '" + listedName + "'");
        Assert.assertEquals(productPage.getProductPrice(), listedPrice,
                "Product page price differs from the search result price");
        Assert.assertTrue(productPage.isAvailable(), "Product is not available to buy");
    }
}
