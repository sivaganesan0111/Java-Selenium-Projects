package com.orangehrm.automation.tests;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.orangehrm.automation.base.BaseTest;
import com.orangehrm.automation.config.ConfigReader;
import com.orangehrm.automation.reports.ExtentTestManager;
import com.orangehrm.automation.utilities.ScreenshotUtils;
import com.orangehrm.automation.pages.OrangeHRMLoginPage;
import org.testng.Assert;
import org.testng.annotations.Test;

public class OrangeHRMLoginTest extends BaseTest {

    @Test(description = "TC01 - Verify OrangeHRM Login with Valid Credentials", groups = {"orangehrm", "regression"})
    public void verifyLoginWithValidCredentials() {
        step("Open the OrangeHRM login page");
        OrangeHRMLoginPage loginPage = new OrangeHRMLoginPage(driver()).openLoginPage();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page is not displayed");

        step("Enter the username and password");
        loginPage.enterUsername(ConfigReader.get("orangehrm.username"))
                .enterPassword(ConfigReader.get("orangehrm.password"));

        step("Click the Login button");
        loginPage.clickLogin();

        step("Verify the Dashboard is displayed");
        Assert.assertTrue(loginPage.isDashboardDisplayed(), "Dashboard is not displayed after login");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/dashboard/index"),
                "Unexpected URL after login: " + loginPage.getCurrentUrl());
        Assert.assertEquals(loginPage.getDashboardHeading(), "Dashboard", "Unexpected page heading");

        step("Capture the Dashboard screenshot");
        String screenshot = ScreenshotUtils.capture(driver(), "OrangeHRM_Dashboard")
                .orElseThrow(() -> new AssertionError("Dashboard screenshot could not be captured"));
        ExtentTestManager.getTest().pass("Dashboard after successful login",
                MediaEntityBuilder.createScreenCaptureFromBase64String(screenshot).build());
    }
}
