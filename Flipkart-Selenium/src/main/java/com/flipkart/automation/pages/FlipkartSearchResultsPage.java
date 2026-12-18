package com.flipkart.automation.pages;

import com.flipkart.automation.base.BasePage;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Product listing shown after a search. Every product card carries its product id in {@code data-id}. */
public class FlipkartSearchResultsPage extends BasePage {

    private static final String CARD = "div[data-id]";
    private static final By CARD_IMAGE = By.cssSelector("a[href*='/p/'] img[alt]");
    private static final By CARD_PRICE = By.xpath(".//div[starts-with(normalize-space(text()),'₹')]");

    private static final By RESULT_HEADING = By.xpath("//span[starts-with(normalize-space(text()),'Showing')]");
    private static final By PRODUCT_CARDS = By.cssSelector(CARD);
    private static final By PRODUCT_IMAGES = By.cssSelector(CARD + " a[href*='/p/'] img[alt]");

    private static final By NEXT_PAGE = By.xpath(
            "//a[contains(@href,'page=') and translate(normalize-space(),'next','NEXT')='NEXT']");

    public FlipkartSearchResultsPage(WebDriver driver) {
        super(driver);
    }

    FlipkartSearchResultsPage waitUntilLoaded() {
        waitUntilReady("search results",
                () -> isDisplayed(RESULT_HEADING) && !driver.findElements(PRODUCT_IMAGES).isEmpty());
        return this;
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

    /** Returns the selling price, in rupees, listed for the first product matching the given text. */
    public int getProductPrice(String partialName) {
        return readFromCard(partialName, card -> parsePrice(card.findElement(CARD_PRICE).getText()));
    }

    /** Opens the next results page. Returns false when this is the last one. */
    public boolean goToNextPage() {
        if (!isDisplayed(NEXT_PAGE)) {
            return false;
        }
        String previousHeading = getResultHeading();
        List<String> previousNames = getProductNames();
        click(NEXT_PAGE);
        waitUntilReady("next page of search results", () -> isDisplayed(RESULT_HEADING)
                && !getResultHeading().equals(previousHeading)
                && !getProductNames().equals(previousNames));
        return true;
    }

    /** Opens the first product whose name contains the given text and follows it into its new tab. */
    public FlipkartProductPage selectProductByName(String partialName) {
        String productId = readFromCard(partialName, card -> card.getDomAttribute("data-id"));
        Set<String> knownWindows = driver.getWindowHandles();
        click(By.cssSelector("div[data-id='" + productId + "'] a[href*='/p/']"));
        switchToWindow(knownWindows);
        return new FlipkartProductPage(driver).waitUntilLoaded();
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
