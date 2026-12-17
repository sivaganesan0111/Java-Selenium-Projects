package com.orangehrm.automation.base;

import com.orangehrm.automation.driver.DriverManager;
import com.orangehrm.automation.listeners.TestListener;
import com.orangehrm.automation.reports.ExtentTestManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

/**
 * Gives every test method its own browser session. {@link TestListener} adds reporting and captures
 * failure screenshots before {@link #tearDown()} closes the browser.
 */
@Listeners(TestListener.class)
public abstract class BaseTest {

    private final Logger log = LogManager.getLogger(getClass());

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverManager.startDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }

    protected WebDriver driver() {
        return DriverManager.getDriver();
    }

    /** Records a step in both the log and the HTML report. */
    protected void step(String message) {
        log.info("STEP {}", message);
        ExtentTestManager.logInfo(message);
    }
}
