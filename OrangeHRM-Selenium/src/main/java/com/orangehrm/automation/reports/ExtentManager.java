package com.orangehrm.automation.reports;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.orangehrm.automation.config.ConfigReader;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Owns the single ExtentReports instance of an execution, written to a timestamped HTML file. */
public final class ExtentManager {

    private static final ExtentReports REPORTS = create();

    private ExtentManager() {
    }

    public static ExtentReports getReports() {
        return REPORTS;
    }

    private static ExtentReports create() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS"));
        ExtentSparkReporter spark = new ExtentSparkReporter(
                Path.of("reports", "ExtentReport_" + timestamp + ".html").toString());
        spark.config().setDocumentTitle("OrangeHRM Automation Report");
        spark.config().setReportName("OrangeHRM Selenium Test Results");

        ExtentReports reports = new ExtentReports();
        reports.attachReporter(spark);
        reports.setSystemInfo("Application", ConfigReader.get("orangehrm.loginUrl"));
        reports.setSystemInfo("Browser", ConfigReader.get("browser"));
        reports.setSystemInfo("Headless", ConfigReader.get("headless"));
        reports.setSystemInfo("OS", System.getProperty("os.name"));
        reports.setSystemInfo("Java", System.getProperty("java.version"));
        return reports;
    }
}
