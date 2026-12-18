# Flipkart-Selenium

UI test automation for [Flipkart](https://www.flipkart.com/) using Java 17, Selenium 4, TestNG and the Page Object Model.

## Prerequisites

- JDK 17, with `JAVA_HOME` pointing to it (check with `mvn -version`)
- Maven 3.9 or later
- Chrome, Firefox or Edge. Selenium Manager resolves the browser driver, so no driver download is needed.

## Run the tests

| Purpose | Command |
| --- | --- |
| Full regression suite | `mvn clean test` |
| Smoke suite | `mvn clean test -DsuiteXmlFile=testng-smoke.xml` |
| Choose a browser | `mvn clean test -Dbrowser=edge` |
| Headless | `mvn clean test -Dheadless=true` |
| Selenium Grid | `mvn clean test -DgridUrl=http://localhost:4444` |
| One test class | `mvn clean test -Dtest=FlipkartSearchTest` |
| One test method | `mvn clean test "-Dtest=FlipkartSearchTest#verifyProductSearch"` |
| Override test data | `mvn clean test -Dtest=FlipkartFashionShirtTest "-Dfashion.size=L"` |

In PowerShell, quote any `-D` argument that contains a dot in its name, for example `"-Dproduct.name=..."`.

Tests run one at a time by default. To run them in parallel, set `parallel="methods"` and `thread-count` in the suite file; every thread has its own browser.

## Results

- `reports/ExtentReport_<timestamp>.html`: one report per run, with step screenshots and failure screenshots embedded. Its styling loads from the internet, so it looks plain offline
- `screenshots/`: screenshots as PNG files
- `logs/automation.log`: execution log

## Configuration and test data

Execution settings and business data are kept apart, so either can change without touching the other. Any key of either file can be overridden with `-Dkey=value`.

- `src/test/resources/config.properties`: execution settings: browser, headless, `gridUrl`, timeouts, `retry.count` and `search.maxPages`.
- `src/test/resources/testdata/testdata.properties`: business data: the product of TC04, the fashion product and size, and the EMI category, brand and banner.
- `src/test/resources/testdata/FlipkartTestData.xlsx`: search data for TC02 (`SearchTerms`) and TC03 (`StorageDevices`). Add a row to add a test run.
- `src/test/resources/testdata/Flipkart_AddToCart_TestData.xlsx` (sheet `AddToCart`): rows for `FlipkartAddToCartTest`. Rows with `Execute` = `N` are reported as skipped.

If a configured product is discontinued, out of stock or no longer promoted, update its keys in `testdata.properties`.

### Retries

A test that fails because of the browser or the live site, such as a timeout, is run again up to `retry.count` times (default 1; 0 disables retries). The report keeps only the final attempt. Assertion failures are real defects and website restrictions such as rate limits do not clear up on an immediate retry, so neither is retried.

## Test cases

| ID | Scenario | Class | Groups |
| --- | --- | --- | --- |
| TC01 | Homepage launch | `FlipkartHomeTest` | smoke, regression |
| TC02 | Product search | `FlipkartSearchTest` | smoke, regression |
| TC03 | Storage device search and selection | `FlipkartSearchTest` | regression |
| TC04 | Product name and price | `FlipkartProductTest` | regression |
| FK_TC_ADD_001 | Add a storage variant and quantity from Excel | `FlipkartAddToCartTest` | regression |
| TC_FLIPKART_FASHION_SHIRT_001 | Fashion > Shirts & Tees > Men > shirt in size XL > Add to cart | `FlipkartFashionShirtTest` | regression |
| TC_FLIPKART_MOBILE_EMI_001 | Mobiles > Motorola > banner > Buy with EMI | `FlipkartMobileEmiTest` | regression |

## Framework design

```
src/main/java/com/flipkart/automation
├── base         BaseComponent (synchronized element actions, block-page detection)
│                BasePage (navigation, header(), loginPrompt())    BaseTest (browser per test, step(), screenshots)
├── components   HeaderComponent (search, cart count), LoginPromptComponent: UI parts shared by many pages
├── pages        Page Objects. BaseListingPage holds paging and product opening for every product listing
├── config       ConfigReader (execution settings), TestData (business data)
├── driver       DriverFactory (local or Grid; chrome, firefox, edge), DriverManager (one driver per thread)
├── listeners    TestListener (report, failure screenshots), RetryAnalyzer + RetryTransformer
├── reports      ExtentManager, ExtentTestManager
└── utilities    WaitUtils, ElementUtils, ExcelUtils, ScreenshotUtils
src/test/java/com/flipkart/automation
├── tests          one class per feature
└── dataproviders  Excel-backed TestNG data providers
```

Conventions:

- **Locators are private** to their Page Object or component; tests only call page methods and assert.
- **Page methods that navigate return the next Page Object**, which waits until it has loaded, so tests read as a flow: `home.open().openCategory("Mobiles").openBrand("Motorola").openBanner(src)`.
- **No `Thread.sleep()` and no implicit waits.** Every wait is explicit and states what it waits for, and stale or covered elements are retried.
- **A new page** extends `BasePage`, or `BaseListingPage` for a product listing. **A UI part on several pages** becomes a component extending `BaseComponent`.

## Known limits

- **EMI stops at login.** Tests run as a guest, so the EMI test verifies that Flipkart shows its login prompt. It does not log in, enter personal details or place an order.
- **Flipkart limits request rates.** Running the suite several times in a short period can make the cart show "Something went wrong" or "Add to Cart Failed" (HTTP 429). Affected tests fail with a message that says so; wait a while before running again.
- **The site is live.** Flipkart can change its markup, rotate promotional banners, show a CAPTCHA or block automated traffic, especially from cloud networks such as GitHub Actions runners. The framework reports recognized block pages as a website restriction and does not try to bypass them.
