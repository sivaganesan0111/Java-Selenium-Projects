package com.flipkart.automation.pages;

import com.flipkart.automation.base.BasePage;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Fashion category listing, such as Shirts & Tees. Unlike search results, its cards carry the product name
 * as text instead of an image alt, and there is no "Showing ... results" heading.
 */
public class FlipkartFashionListingPage extends BasePage {

    private static final By PRODUCT_CARDS = By.cssSelector("div[data-id]");
    private static final By SHIRTS_CATEGORY = By.xpath("//a[normalize-space()='Shirts']");
    private static final By TSHIRTS_CATEGORY = By.xpath("//a[normalize-space()='T-shirts']");
    private static final String GENDER_SECTION = "//section[.//div[normalize-space(text())='Gender']]";
    private static final By GENDER_HEADER = By.xpath(GENDER_SECTION + "//div[normalize-space(text())='Gender']");
    // Applied filters are listed as removable chips in the section headed "Filters".
    private static final By APPLIED_FILTERS = By.xpath("//section[.//span[normalize-space()='Filters']]");
    private static final By NEXT_PAGE = By.xpath(
            "//a[contains(@href,'page=') and translate(normalize-space(),'next','NEXT')='NEXT']");

    public FlipkartFashionListingPage(WebDriver driver) {
        super(driver);
    }

    FlipkartFashionListingPage waitUntilLoaded() {
        waitUntilReady("fashion product listing", () -> !driver.findElements(PRODUCT_CARDS).isEmpty());
        log.info("Listing opened: {}", driver.getTitle());
        return this;
    }

    /** Shirts & Tees lists both Shirts and T-shirts in its category tree. */
    public boolean isShirtsAndTeesCategory() {
        return isDisplayed(SHIRTS_CATEGORY) && isDisplayed(TSHIRTS_CATEGORY);
    }

    /** Ticks the given option of the Gender filter and waits until the listing shows it as applied. */
    public FlipkartFashionListingPage selectGender(String gender) {
        if (isFilterApplied(gender)) {
            return this;
        }
        By option = By.xpath(GENDER_SECTION + "//div[@title='" + gender + "']//label");
        if (!isDisplayed(option)) {
            click(GENDER_HEADER);
        }
        click(option);
        waitUntilReady("Gender filter '" + gender + "' to be applied",
                () -> isFilterApplied(gender) && !driver.findElements(PRODUCT_CARDS).isEmpty());
        log.info("Gender filter applied: {}", gender);
        return this;
    }

    /** Whether an applied-filter chip shows the given value. Chips read as "✕Men", so the icon is ignored. */
    public boolean isFilterApplied(String value) {
        if (!isDisplayed(APPLIED_FILTERS)) {
            return false;
        }
        String text = waits.until("applied filters", d -> d.findElement(APPLIED_FILTERS).getText());
        return Arrays.stream(text.split("\\R"))
                .map(line -> line.replaceAll("^[^\\p{L}\\d]+", "").trim())
                .anyMatch(value::equalsIgnoreCase);
    }

    /** Whether a product with exactly this name is listed on the current page. */
    public boolean isProductListed(String productName) {
        return !driver.findElements(cardNamed(productName)).isEmpty();
    }

    /** Opens the next listing page. Returns false when this is the last one. */
    public boolean goToNextPage() {
        if (!isDisplayed(NEXT_PAGE)) {
            return false;
        }
        List<String> previousIds = cardIds();
        click(NEXT_PAGE);
        waitUntilReady("next listing page", () -> {
            List<String> ids = cardIds();
            return !ids.isEmpty() && !ids.equals(previousIds);
        });
        return true;
    }

    /** Opens the first product with exactly this name and follows it into the new tab it opens in. */
    public FlipkartProductPage selectProduct(String productName) {
        String productId = waits.until("card of '" + productName + "'",
                d -> d.findElement(cardNamed(productName)).getDomAttribute("data-id"));
        log.info("Open product {} ({})", productName, productId);
        Set<String> knownWindows = driver.getWindowHandles();
        click(By.cssSelector("div[data-id='" + productId + "'] a[href*='/p/']"));
        switchToWindow(knownWindows);
        return new FlipkartProductPage(driver).waitUntilLoaded();
    }

    private List<String> cardIds() {
        return waits.until("product cards", d -> d.findElements(PRODUCT_CARDS).stream()
                .map((WebElement card) -> card.getDomAttribute("data-id"))
                .toList());
    }

    private static By cardNamed(String productName) {
        return By.xpath("//div[@data-id][.//*[normalize-space(text())='" + productName + "']]");
    }
}
