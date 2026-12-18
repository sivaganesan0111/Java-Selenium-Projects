# Flipkart-Selenium

UI test automation for [Flipkart](https://www.flipkart.com/) using Java 17, Selenium 4, TestNG and the Page Object Model.

## Prerequisites

- JDK 17, with `JAVA_HOME` pointing to it (check with `mvn -version`)
- Maven 3.9 or later
- Chrome or Firefox. Selenium Manager resolves the browser driver, so no driver download is needed.

## Run the tests

| Purpose | Command |
| --- | --- |
| Full suite | `mvn clean test` |
| Choose a browser | `mvn clean test -Dbrowser=firefox` |
| Headless | `mvn clean test -Dbrowser=chrome -Dheadless=true` |
| Another suite file | `mvn clean test -DsuiteXmlFile=testng.xml` |
| One test class | `mvn clean test -Dtest=FlipkartCartTest` |
| One test method | `mvn clean test "-Dtest=FlipkartCartTest#verifyQuantityUpdate"` |
| One group | `mvn clean test "-Dtest=Flipkart*Test" -Dgroups=smoke` |

In PowerShell, quote any `-D` argument that contains a dot in its name, for example `"-Dproduct.name=..."`.

Tests run one at a time by default. To run them in parallel, set `parallel="methods"` and `thread-count` in `testng.xml`.

## Results

- `reports/ExtentReport_<timestamp>.html`: one report per run, with failure screenshots embedded. Its styling loads from the internet, so it looks plain offline
- `screenshots/`: failure screenshots as PNG files
- `logs/automation.log`: execution log

## Configuration and test data

- `src/test/resources/config.properties` holds the browser, timeouts and the product used by the product, cart and checkout tests. Any key can be overridden with `-Dkey=value`.
- `src/test/resources/testdata/FlipkartTestData.xlsx` holds the search data for TC02 (`SearchTerms`) and TC03 (`StorageDevices`). Add a row to add a test run.
- `src/test/resources/testdata/Flipkart_AddToCart_TestData.xlsx` (sheet `AddToCart`, path set by `testdata.addToCart`) holds the rows for `FlipkartAddToCartTest`. Rows with `Execute` = `N` are reported as skipped. `search.maxPages` sets how many result pages are checked before the product is reported as unavailable.

If the configured product is discontinued or out of stock, update `product.searchTerm`, `product.name` and the `StorageDevices` sheet.

## Test cases

| ID | Scenario | Class | Groups |
| --- | --- | --- | --- |
| TC01 | Homepage launch | `FlipkartHomeTest` | smoke, regression |
| TC02 | Product search | `FlipkartSearchTest` | smoke, regression |
| TC03 | Storage device search and selection | `FlipkartSearchTest` | regression |
| TC04 | Product name and price | `FlipkartProductTest` | regression |
| TC05 | Add to cart | `FlipkartCartTest` | smoke, regression |
| TC06 | Product in cart | `FlipkartCartTest` | regression |
| TC07 | Quantity update | `FlipkartCartTest` | regression |
| TC08 | Remove from cart | `FlipkartCartTest` | regression |
| FK_TC_ADD_001 | Add a storage variant and quantity from Excel | `FlipkartAddToCartTest` | regression |
| TC09 | Checkout navigation | `FlipkartCheckoutTest` | regression |

## Project layout

- `src/main/java/com/flipkart/automation`: the framework (`base`, `driver`, `pages`, `utilities`, `config`, `listeners`, `reports`)
- `src/test/java/com/flipkart/automation`: the tests and data providers

## Known limits

- **Checkout stops at login.** Tests run as a guest, so TC09 verifies that checkout opens Flipkart's login panel. It does not log in, enter personal details or place an order.
- **Flipkart limits request rates.** Running the suite several times in a short period can make the cart show "Something went wrong" or "Add to Cart Failed" (HTTP 429). Affected tests fail with a message that says so; wait a while before running again.
- **The site is live.** Flipkart can change its markup, show a CAPTCHA or block automated traffic, especially from cloud networks such as GitHub Actions runners. The framework reports recognized block pages as a website restriction and does not try to bypass them.
