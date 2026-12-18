package com.flipkart.automation.listeners;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.MediaEntityBuilder;
import com.flipkart.automation.driver.DriverManager;
import com.flipkart.automation.reports.ExtentManager;
import com.flipkart.automation.reports.ExtentTestManager;
import com.flipkart.automation.utilities.ScreenshotUtils;
import java.util.Arrays;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/** Publishes TestNG results to the log and the Extent report, with a screenshot for each failure. */
public class TestListener implements ITestListener {

    private static final Logger LOG = LogManager.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        LOG.info("START {}", displayName(result));
        startReportEntry(result);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        LOG.info("PASSED {}", displayName(result));
        ExtentTestManager.getTest().pass("Test passed");
        ExtentTestManager.endTest();
    }

    @Override
    public void onTestFailure(ITestResult result) {
        LOG.error("FAILED {}", displayName(result), result.getThrowable());
        ExtentTest test = currentEntry(result);
        test.fail(result.getThrowable());
        if (DriverManager.hasDriver()) {
            attachBrowserState(test, result);
        }
        ExtentTestManager.endTest();
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        ExtentTest test = currentEntry(result);
        if (result.wasRetried()) {
            // The RetryAnalyzer runs the test again; only the final attempt belongs in the report.
            LOG.warn("RETRYING {} after: {}", displayName(result), String.valueOf(result.getThrowable()));
            ExtentManager.getReports().removeTest(test);
            ExtentTestManager.endTest();
            return;
        }
        LOG.warn("SKIPPED {}", displayName(result), result.getThrowable());
        if (result.getThrowable() == null) {
            test.skip("Test skipped");
        } else {
            test.skip(result.getThrowable());
        }
        ExtentTestManager.endTest();
    }

    @Override
    public void onFinish(ITestContext context) {
        ExtentManager.getReports().flush();
    }

    /** TestNG can finish a test without starting it, for example when the browser fails to start. */
    private ExtentTest currentEntry(ITestResult result) {
        ExtentTest test = ExtentTestManager.getTest();
        return test == null ? startReportEntry(result) : test;
    }

    private ExtentTest startReportEntry(ITestResult result) {
        return ExtentTestManager.startTest(displayName(result), result.getMethod().getGroups());
    }

    private void attachBrowserState(ExtentTest test, ITestResult result) {
        WebDriver driver = DriverManager.getDriver();
        try {
            test.info("Page at failure: " + driver.getTitle() + " | " + driver.getCurrentUrl());
        } catch (WebDriverException e) {
            LOG.warn("Unable to read the page state after failure", e);
        }
        ScreenshotUtils.capture(driver, result.getMethod().getMethodName())
                .ifPresent(image -> test.fail("Screenshot at failure",
                        MediaEntityBuilder.createScreenCaptureFromBase64String(image).build()));
    }

    private String displayName(ITestResult result) {
        String description = result.getMethod().getDescription();
        String name = description == null || description.isBlank() ? result.getMethod().getMethodName() : description;
        Object[] parameters = result.getParameters();
        return parameters.length == 0 ? name : name + " " + Arrays.toString(parameters);
    }
}
