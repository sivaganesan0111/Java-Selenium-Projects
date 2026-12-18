package com.flipkart.automation.pages;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Product listing shown after a search. Each card names its product in the alt text of its image. */
public class FlipkartSearchResultsPage extends BaseListingPage {

    private static final By CARD_IMAGE = By.cssSelector("a[href*='/p/'] img[alt]");
    private static final By CARD_PRICE = By.xpath(".//div[starts-with(normalize-space(text()),'₹')]");
    private static final By RESULT_HEADING = By.xpath("//span[starts-with(normalize-space(text()),'Showing')]");
    private static final By PRODUCT_IMAGES = By.cssSelector("div[data-id] a[href*='/p/'] img[alt]");

    public FlipkartSearchResultsPage(WebDriver driver) {
        super(driver);
    }

    FlipkartSearchResultsPage waitUntilLoaded() {
        waitUntilReady("search results", this::isListingReady);
        return this;
    }

    @Override
    protected boolean isListingReady() {
        return isDisplayed(RESULT_HEADING) && isPresent(PRODUCT_IMAGES);
    }

    /** Returns the summary line, for example: Showing 1 – 40 of 302 results for "pen drive". */
    public String getResultHeading() {
        return getText(RESULT_HEADING);
    }

    /** Returns the full, untruncated names of the listed products. */
    public List<String> getProductNames() {
        return waits.until("product names to be listed", d -> d.findElements(PRODUCT_IMAGES).stream()
                .map(this::nameOf)
                .toList());
    }

    /** Returns the full name of the first product whose name contains the given text. */
    public String getProductName(String partialName) {
        return readFromCard(partialName, card -> nameOf(card.findElement(CARD_IMAGE)));
    }

    /**
     * Returns the full name of the first listed product of the given model and storage. The name must start
     * with the model, which rules out accessories such as "Back Cover for Samsung Galaxy ...".
     */
    public Optional<String> findProductVariant(String model, String storage) {
        String expected = model.toLowerCase(Locale.ROOT);
        return getProductNames().stream()
                .filter(name -> name.toLowerCase(Locale.ROOT).startsWith(expected) && containsStorage(name, storage))
                .findFirst();
    }

    /** Like {@link #findProductVariant(String, String)}, but also checks up to {@code maxPages} result pages. */
    public Optional<String> findProductVariant(String model, String storage, int maxPages) {
        return findOnPages(maxPages, () -> findProductVariant(model, storage));
    }

    /** Returns the selling price, in rupees, listed for the first product matching the given text. */
    public int getProductPrice(String partialName) {
        return readFromCard(partialName, card -> parsePrice(card.findElement(CARD_PRICE).getText()));
    }

    /** Opens the first product whose name contains the given text. */
    public FlipkartProductPage selectProductByName(String partialName) {
        return openProductCard(readFromCard(partialName, card -> card.getDomAttribute("data-id")));
    }

    /** Finds the first matching card and reads from it in one step, so a re-render only causes another attempt. */
    private <T> T readFromCard(String partialName, Function<WebElement, T> reader) {
        String expected = partialName.toLowerCase(Locale.ROOT);
        return waits.until("a search result containing '" + partialName + "'",
                d -> d.findElements(PRODUCT_CARDS).stream()
                        .filter(card -> card.findElements(CARD_IMAGE).stream()
                                .anyMatch(image -> nameOf(image).toLowerCase(Locale.ROOT).contains(expected)))
                        .findFirst()
                        .map(reader)
                        .orElse(null));
    }

    private String nameOf(WebElement productImage) {
        return productImage.getDomAttribute("alt");
    }
}
