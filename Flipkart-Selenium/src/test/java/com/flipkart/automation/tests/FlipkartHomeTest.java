package com.flipkart.automation.tests;

import com.flipkart.automation.base.BaseTest;
import com.flipkart.automation.pages.FlipkartHomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class FlipkartHomeTest extends BaseTest {

    @Test(description = "TC01 - Verify Flipkart homepage launch", groups = {"smoke", "regression"})
    public void verifyHomepageLaunch() {
        step("Open the Flipkart homepage");
        FlipkartHomePage homePage = new FlipkartHomePage(driver()).open();

        step("Verify the title, search field and cart link, with the login popup dismissed");
        Assert.assertTrue(homePage.getTitle().contains("Online Shopping"),
                "Unexpected homepage title: " + homePage.getTitle());
        Assert.assertTrue(homePage.isLoaded(), "Search field or cart link is not displayed");
        Assert.assertFalse(homePage.isLoginPopupDisplayed(), "Login popup is still displayed");
    }
}
