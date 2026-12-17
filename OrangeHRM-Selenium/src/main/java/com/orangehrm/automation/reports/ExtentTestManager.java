package com.orangehrm.automation.reports;

import com.aventstack.extentreports.ExtentTest;

/** Holds the report entry of the test running on the current thread. */
public final class ExtentTestManager {

    private static final ThreadLocal<ExtentTest> CURRENT = new ThreadLocal<>();

    private ExtentTestManager() {
    }

    public static ExtentTest startTest(String name, String... groups) {
        ExtentTest test = ExtentManager.getReports().createTest(name).assignCategory(groups);
        CURRENT.set(test);
        return test;
    }

    /** Returns the current entry, or null when no test has been started on this thread. */
    public static ExtentTest getTest() {
        return CURRENT.get();
    }

    public static void logInfo(String message) {
        ExtentTest test = CURRENT.get();
        if (test != null) {
            test.info(message);
        }
    }

    public static void endTest() {
        CURRENT.remove();
    }
}
