package com.flipkart.automation.pages;

import java.util.Arrays;
import java.util.Optional;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Fashion category listing, such as Shirts & Tees. Unlike search results, its cards carry the product name
 * as text instead of an image alt, and there is no "Showing ... results" heading.
 */
public class FlipkartFashionListingPage extends BaseListingPage {

    private static final By SHIRTS_CATEGORY = By.xpath("//a[normalize-space()='Shirts']");
    private static final By TSHIRTS_CATEGORY = By.xpath("//a[normalize-space()='T-shirts']");
    // Applied filters are listed as removable chips in the section headed "Filters".
    private static final By APPLIED_FILTERS = By.xpath("//section[.//span[normalize-space()='Filters']]");

    public FlipkartFashionListingPage(WebDriver driver) {
        super(driver);
    }

    FlipkartFashionListingPage waitUntilLoaded() {
        waitUntilReady("fashion product listing", this::isListingReady);
        log.info("Listing opened: {}", driver.getTitle());
        return this;
    }

    @Override
    protected boolean isListingReady() {
        return isPresent(PRODUCT_CARDS);
    }

    /** Shirts & Tees lists both Shirts and T-shirts in its category tree. */
    public boolean isShirtsAndTeesCategory() {
        return isDisplayed(SHIRTS_CATEGORY) && isDisplayed(TSHIRTS_CATEGORY);
    }

    /** Ticks the given option of the Gender filter. */
    public FlipkartFashionListingPage selectGender(String gender) {
        return selectFilter("Gender", gender);
    }

    /**
     * Ticks an option of any filter section, such as Gender, Brand or Size, and waits until the listing shows
     * it as applied. The section is expanded first when its options are collapsed.
     */
    public FlipkartFashionListingPage selectFilter(String filter, String option) {
        if (isFilterApplied(option)) {
            return this;
        }
        String section = "//section[.//div[normalize-space(text())='" + filter + "']]";
        By optionLabel = By.xpath(section + "//div[@title='" + option + "']//label");
        if (!isDisplayed(optionLabel)) {
            click(By.xpath(section + "//div[normalize-space(text())='" + filter + "']"));
        }
        click(optionLabel);
        waitUntilReady(filter + " filter '" + option + "' to be applied",
                () -> isFilterApplied(option) && isListingReady());
        log.info("{} filter applied: {}", filter, option);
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
        return isPresent(cardNamed(productName));
    }

    /** Whether a product with exactly this name is listed on this or one of the next pages, up to {@code maxPages}. */
    public boolean findProduct(String productName, int maxPages) {
        return findOnPages(maxPages, () -> Optional.of(productName).filter(this::isProductListed)).isPresent();
    }

    /** Opens the first product with exactly this name. */
    public FlipkartProductPage selectProduct(String productName) {
        String productId = waits.until("card of '" + productName + "'",
                d -> d.findElement(cardNamed(productName)).getDomAttribute("data-id"));
        return openProductCard(productId);
    }

    private static By cardNamed(String productName) {
        return By.xpath("//div[@data-id][.//*[normalize-space(text())='" + productName + "']]");
    }
}
