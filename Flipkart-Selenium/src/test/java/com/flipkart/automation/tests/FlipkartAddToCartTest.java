package com.flipkart.automation.tests;

import com.flipkart.automation.base.BaseTest;
import com.flipkart.automation.config.ConfigReader;
import com.flipkart.automation.dataproviders.AddToCartData;
import com.flipkart.automation.dataproviders.TestDataProvider;
import com.flipkart.automation.pages.FlipkartCartPage;
import com.flipkart.automation.pages.FlipkartHomePage;
import com.flipkart.automation.pages.FlipkartProductPage;
import com.flipkart.automation.pages.FlipkartSearchResultsPage;
import java.util.Optional;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

/** Adds the product variant and quantity of each Excel row to the cart of a new guest session. */
public class FlipkartAddToCartTest extends BaseTest {

    @Test(description = "Add to cart from Excel", groups = "regression",
            dataProvider = "addToCart", dataProviderClass = TestDataProvider.class)
    public void FK_TC_ADD_001(AddToCartData data) {
        if (!data.execute()) {
            throw new SkipException(data.testCaseId() + " skipped: Execute = N");
        }
        String product = data.productKeyword();
        String storage = data.storage();

        step("Product searched: " + data.searchKeyword());
        FlipkartSearchResultsPage results = new FlipkartHomePage(driver()).open().searchFor(data.searchKeyword());
        int maxPages = ConfigReader.getInt("search.maxPages");
        int page = 1;
        Optional<String> listedName = results.findProductVariant(product, storage);
        while (listedName.isEmpty() && page < maxPages && results.goToNextPage()) {
            page++;
            step("Not listed yet, checking results page " + page);
            listedName = results.findProductVariant(product, storage);
        }
        Assert.assertTrue(listedName.isPresent(), "Product unavailable: '" + product + "' with " + storage
                + " is not listed in the first " + page + " result page(s) for '" + data.searchKeyword() + "'");

        step("Open the product: " + listedName.get());
        FlipkartProductPage productPage = results.selectProductByName(listedName.get());
        Assert.assertTrue(productPage.isVariant(product, storage),
                "Product page does not show '" + product + "' with " + storage + ": " + productPage.getProductName());
        step("Storage variant verified: " + storage);
        Assert.assertTrue(productPage.isAvailable(),
                "Product unavailable: '" + listedName.get() + "' is out of stock");

        step("Add the product and open the cart");
        FlipkartCartPage cartPage = productPage.addToCart().goToCart();
        Assert.assertTrue(cartPage.containsVariant(product, storage),
                "Cart does not contain '" + product + "' with " + storage);

        step("Quantity requested: " + data.quantity());
        Assert.assertTrue(cartPage.updateQuantity(product, data.quantity()),
                "Flipkart does not offer quantity " + data.quantity() + " for this product");

        int actualQuantity = cartPage.getQuantity(product);
        step("Quantity present in cart: " + actualQuantity);
        Assert.assertEquals(actualQuantity, data.expectedCartQuantity(), "Unexpected cart quantity");
        Assert.assertTrue(cartPage.containsVariant(product, storage),
                "Cart no longer contains '" + product + "' with " + storage);

        attachScreenshot(data.testCaseId());
    }
}
