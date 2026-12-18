package com.orangehrm.automation.tests;

import com.aventstack.extentreports.MediaEntityBuilder;
import com.orangehrm.automation.base.BaseTest;
import com.orangehrm.automation.config.ConfigReader;
import com.orangehrm.automation.pages.OrangeHRMDashboardPage;
import com.orangehrm.automation.pages.OrangeHRMLoginPage;
import com.orangehrm.automation.pages.OrangeHRMRecruitmentPage;
import com.orangehrm.automation.reports.ExtentTestManager;
import com.orangehrm.automation.utilities.ExcelExportUtils;
import com.orangehrm.automation.utilities.ScreenshotUtils;
import com.orangehrm.automation.utilities.TableData;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * TC_ORANGEHRM_RECRUITMENT_001: exports every OrangeHRM Recruitment candidate record, across all pages,
 * to an Excel workbook in the Downloads folder and validates the workbook.
 */
public class OrangeHRMRecruitmentRecordsTest extends BaseTest {

    private static final String EXCEL_FILE_NAME = "OrangeHRM_Recruitment_Records.xlsx";
    private static final String SHEET_NAME = "Recruitment_Records";

    @Test(description = "TC_ORANGEHRM_RECRUITMENT_001 - Verify recruitment records export to Excel",
            groups = {"orangehrm", "regression"})
    public void verifyRecruitmentRecordsExportToExcel() {
        step("Launch OrangeHRM");
        OrangeHRMLoginPage loginPage = new OrangeHRMLoginPage(driver()).openLoginPage();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page is not displayed");

        step("Log in with the configured credentials");
        loginPage.enterUsername(ConfigReader.get("orangehrm.username"))
                .enterPassword(ConfigReader.get("orangehrm.password"))
                .clickLogin();

        step("Verify the Dashboard");
        Assert.assertTrue(loginPage.isDashboardDisplayed(), "Dashboard is not displayed after login");
        Assert.assertEquals(loginPage.getDashboardHeading(), "Dashboard", "Unexpected heading after login");
        attachScreenshot("OrangeHRM_Dashboard");

        step("Navigate to Recruitment");
        OrangeHRMRecruitmentPage recruitment = new OrangeHRMDashboardPage(driver()).openRecruitment();
        Assert.assertTrue(recruitment.isRecruitmentHeadingDisplayed(), "Recruitment page is not displayed");

        int recordsFound = recruitment.getRecordsFoundCount();
        step("Records Found shown by the application: " + recordsFound);
        attachScreenshot("OrangeHRM_Recruitment_Records");

        step("Extract the table headers and the records of every page");
        TableData extracted = recruitment.extractAllRecords();
        step("Columns: " + extracted.headers());
        step("Total records extracted: " + extracted.rowCount());
        Assert.assertFalse(extracted.headers().isEmpty(), "No table headers were found");
        Assert.assertEquals(extracted.rowCount(), recordsFound,
                "Extracted record count does not match the Records Found count");

        step("Export the records to Excel");
        Path excelFile = ExcelExportUtils.writeTable(
                ExcelExportUtils.downloadsDirectory().resolve(EXCEL_FILE_NAME), SHEET_NAME, extracted);
        step("Excel file saved: " + excelFile);

        step("Validate the Excel file");
        Assert.assertTrue(Files.isRegularFile(excelFile), "Excel file was not created: " + excelFile);
        Assert.assertTrue(fileSize(excelFile) > 0, "Excel file is empty: " + excelFile);
        Assert.assertEquals(ExcelExportUtils.readSheetNames(excelFile), List.of(SHEET_NAME),
                "Unexpected worksheet names");
        TableData exported = ExcelExportUtils.readTable(excelFile, SHEET_NAME);
        Assert.assertEquals(exported.headers(), extracted.headers(), "Exported headers differ from the table");
        Assert.assertEquals(exported.rowCount(), extracted.rowCount(),
                "Exported data row count differs from the extracted record count");
        Assert.assertEquals(exported.rows(), extracted.rows(), "Exported rows differ from the extracted rows");
        step("Excel validation passed: " + exported.rowCount() + " data rows in sheet '" + SHEET_NAME + "'");

        attachScreenshot("OrangeHRM_Recruitment_Final");
    }

    /** Saves a screenshot and embeds it in the report, as OrangeHRMLoginTest does. */
    private void attachScreenshot(String name) {
        ScreenshotUtils.capture(driver(), name).ifPresentOrElse(
                image -> ExtentTestManager.getTest().info("Screenshot: " + name,
                        MediaEntityBuilder.createScreenCaptureFromBase64String(image).build()),
                () -> step("Screenshot could not be captured: " + name));
    }

    private static long fileSize(Path file) {
        try {
            return Files.size(file);
        } catch (IOException e) {
            throw new UncheckedIOException("Unable to read the size of " + file, e);
        }
    }
}
