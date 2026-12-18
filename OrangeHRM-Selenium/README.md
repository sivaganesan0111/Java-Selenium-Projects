# OrangeHRM-Selenium

UI test automation for the [OrangeHRM demo site](https://opensource-demo.orangehrmlive.com/) using Java 17, Selenium 4, TestNG and the Page Object Model.

## Prerequisites

- JDK 17, with `JAVA_HOME` pointing to it (check with `mvn -version`)
- Maven 3.9 or later
- Chrome or Firefox. Selenium Manager resolves the browser driver, so no driver download is needed.

## Run the tests

| Purpose | Command |
| --- | --- |
| Full suite | `mvn clean test` |
| Headless | `mvn clean test -Dheadless=true` |
| Firefox | `mvn clean test -Dbrowser=firefox` |
| Login test only | `mvn clean test "-Dtest=OrangeHRMLoginTest"` |
| Recruitment export test only | `mvn clean test "-Dtest=OrangeHRMRecruitmentRecordsTest"` |

## Results

- `reports/ExtentReport_<timestamp>.html`: one report per run, with screenshots embedded. Its styling loads from the internet, so it looks plain offline.
- `screenshots/`: the Dashboard after login, and any failure screenshots
- `logs/automation.log`: execution log

## Configuration

`src/test/resources/config.properties` holds the browser, timeouts, login URL and the demo site's published credentials. Do not store real credentials there.

## Test cases

| ID | Scenario | Class |
| --- | --- | --- |
| TC01 | Login with valid credentials | `OrangeHRMLoginTest` |
| TC_ORANGEHRM_RECRUITMENT_001 | Export every Recruitment record, across all pages, to `OrangeHRM_Recruitment_Records.xlsx` in the Downloads folder, then validate the workbook | `OrangeHRMRecruitmentRecordsTest` |

The recruitment export replaces the workbook on each run. If the workbook is open in Excel, the file is locked and the test fails with a message saying so; close it before running again.
