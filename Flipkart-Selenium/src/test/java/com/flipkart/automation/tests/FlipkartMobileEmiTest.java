package com.flipkart.automation.tests;

import com.flipkart.automation.base.BaseTest;
import com.flipkart.automation.config.TestData;
import com.flipkart.automation.pages.FlipkartHomePage;
import com.flipkart.automation.pages.FlipkartProductPage;
import com.flipkart.automation.pages.FlipkartStorePage;
import java.util.Locale;
import org.testng.Assert;
import org.testng.annotations.Test;

/** Navigates Mobiles > brand store > promotional banner and selects "Buy with EMI" on the promoted phone. */
public class FlipkartMobileEmiTest extends BaseTest {

    @Test(description = "TC_FLIPKART_MOBILE_EMI_001 - Select Buy with EMI on a Motorola banner product",
            groups = "regression")
    public void verifyBuyWithEmiFromBrandBanner() {
        String category = TestData.get("emi.category");
        String brand = TestData.get("emi.brand");
        String bannerImage = TestData.get("emi.bannerImage");

        step("Open Flipkart and navigate to " + category);
        FlipkartStorePage categoryStore = new FlipkartHomePage(driver()).open().openCategory(category);
        Assert.assertTrue(categoryStore.isBrandDisplayed(brand), category + " store does not show the " + brand + " tile");
        attachScreenshot(category + "_Store");

        step("Select " + brand);
        FlipkartStorePage brandStore = categoryStore.openBrand(brand);
        Assert.assertTrue(brandStore.isStoreOf(brand), "Expected the " + brand + " store but got " + brandStore.getCurrentUrl());
        Assert.assertTrue(brandStore.isBannerDisplayed(bannerImage),
                "Banner unavailable: no image " + bannerImage + " in the " + brand + " store");
        attachScreenshot(brand + "_Store");

        step("Select the banner " + bannerImage);
        FlipkartProductPage productPage = brandStore.openBanner(bannerImage);
        String heading = productPage.getProductName();
        step("Product opened: " + heading);
        Assert.assertTrue(heading.toLowerCase(Locale.ROOT).contains(brand.toLowerCase(Locale.ROOT)),
                "Banner opened a product that is not " + brand + ": " + heading);
        Assert.assertTrue(productPage.isBuyWithEmiDisplayed(), "'Buy with EMI' is not offered for " + heading);
        step("EMI offer: " + productPage.getEmiStartingPrice());
        attachScreenshot("Product_Details");

        step("Select Buy with EMI");
        productPage.selectBuyWithEmi();
        Assert.assertTrue(productPage.loginPrompt().isDisplayed(),
                "Login prompt was not shown after selecting Buy with EMI as a guest");
        attachScreenshot("Buy_With_EMI_Selected");
    }
}
