package com.flipkart.automation.tests;

import com.flipkart.automation.base.BaseTest;
import com.flipkart.automation.config.ConfigReader;
import com.flipkart.automation.pages.FlipkartCartPage;
import com.flipkart.automation.pages.FlipkartCheckoutPage;
import com.flipkart.automation.pages.FlipkartHomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class FlipkartCheckoutTest extends BaseTest {

    @Test(description = "TC09 - Verify checkout navigation without placing an order", groups = "regression")
    public void verifyCheckoutNavigation() {
        step("Add the configured product to the cart");
        FlipkartCartPage cartPage = new FlipkartHomePage(driver()).open()
                .searchFor(ConfigReader.get("product.searchTerm"))
                .selectProductByName(ConfigReader.get("product.name"))
                .addToCart()
                .goToCart();
        Assert.assertTrue(cartPage.isPriceSummaryDisplayed(), "Price summary is not displayed in the cart");

        step("Proceed to checkout");
        FlipkartCheckoutPage checkoutPage = cartPage.proceedToCheckout();

        if (checkoutPage.isLoginRequired()) {
            step("Guest session: Flipkart requires login, so delivery and order summary are not accessible");
            Assert.assertTrue(checkoutPage.isLoginFormDisplayed(), "Checkout login form is incomplete");
        } else {
            step("Verify the delivery or order summary section");
            Assert.assertTrue(checkoutPage.isDeliverySectionDisplayed() || checkoutPage.isOrderSummaryDisplayed(),
                    "No checkout section is displayed");
        }
    }
}
