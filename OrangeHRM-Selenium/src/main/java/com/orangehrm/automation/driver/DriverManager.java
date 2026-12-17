package com.orangehrm.automation.driver;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

/** Owns the WebDriver of the current thread, so tests can run in parallel without sharing sessions. */
public final class DriverManager {

    private static final Logger LOG = LogManager.getLogger(DriverManager.class);
    private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

    private DriverManager() {
    }

    /** Starts a browser for this thread, closing any session left over on it first. */
    public static void startDriver() {
        quitDriver();
        DRIVER.set(DriverFactory.createDriver());
    }

    public static WebDriver getDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            throw new IllegalStateException(
                    "WebDriver has not been started for thread " + Thread.currentThread().getName());
        }
        return driver;
    }

    public static boolean hasDriver() {
        return DRIVER.get() != null;
    }

    /** Quits the browser of this thread. Safe to call repeatedly. */
    public static void quitDriver() {
        WebDriver driver = DRIVER.get();
        if (driver == null) {
            return;
        }
        try {
            driver.quit();
            LOG.info("Browser closed");
        } catch (WebDriverException e) {
            LOG.warn("Browser did not close cleanly", e);
        } finally {
            DRIVER.remove();
        }
    }
}
