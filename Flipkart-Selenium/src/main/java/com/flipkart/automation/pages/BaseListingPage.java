package com.flipkart.automation.pages;

import com.flipkart.automation.base.BasePage;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * A paged product listing, such as search results or a category listing. Every product card carries its
 * product id in {@code data-id}, and a product opens in a new tab.
 */
public abstract class BaseListingPage extends BasePage {

    protected static final By PRODUCT_CARDS = By.cssSelector("div[data-id]");
    private static final By NEXT_PAGE = By.xpath(
            "//a[contains(@href,'page=') and translate(normalize-space(),'next','NEXT')='NEXT']");

    protected BaseListingPage(WebDriver driver) {
        super(driver);
    }

    /** Whether the listing has rendered enough to be read; checked without waiting. */
    protected abstract boolean isListingReady();

    /** Opens the next page of the listing. Returns false when this is the last one. */
    public boolean goToNextPage() {
        if (!isDisplayed(NEXT_PAGE)) {
            return false;
        }
        List<String> previousIds = waits.until("product cards", d -> readCardIds());
        click(NEXT_PAGE);
        waitUntilReady("next listing page", () -> {
            List<String> ids = readCardIds();
            return isListingReady() && !ids.isEmpty() && !ids.equals(previousIds);
        });
        log.info("Moved to the next listing page: {}", getCurrentUrl());
        return true;
    }

    /**
     * Looks for something on the current page and, while it is not found, on the following pages, checking
     * at most {@code maxPages} pages in total.
     */
    public <T> Optional<T> findOnPages(int maxPages, Supplier<Optional<T>> finder) {
        Optional<T> found = finder.get();
        for (int page = 1; found.isEmpty() && page < maxPages && goToNextPage(); page++) {
            found = finder.get();
        }
        return found;
    }

    /** Opens the product card with the given product id and follows it into the new tab it opens in. */
    protected FlipkartProductPage openProductCard(String productId) {
        log.info("Open product card {}", productId);
        Set<String> knownWindows = driver.getWindowHandles();
        click(By.cssSelector("div[data-id='" + productId + "'] a[href*='/p/']"));
        switchToWindow(knownWindows);
        return new FlipkartProductPage(driver).waitUntilLoaded();
    }

    /** Reads the product ids of the current page without waiting, so it is safe inside a wait. */
    private List<String> readCardIds() {
        return driver.findElements(PRODUCT_CARDS).stream()
                .map((WebElement card) -> card.getDomAttribute("data-id"))
                .toList();
    }
}
