package com.flipkart.automation.pages;

import com.flipkart.automation.base.BasePage;
import java.util.Locale;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Product details page: name, price, sizes, add to cart and Buy with EMI. */
public class FlipkartProductPage extends BasePage {

    private static final By PRODUCT_NAME = By.tagName("h1");
    private static final By PRODUCT_PRICE =
            By.xpath("(//h1/following::div[starts-with(normalize-space(text()),'₹')])[1]");
    private static final By BUY_NOW = By.xpath("//div[normalize-space(text())='Buy now']");
    // Electronics show an icon-only button; its SVG clip path is the only semantic hook.
    private static final By ADD_TO_CART_ICON =
            By.xpath("//*[name()='svg'][.//*[contains(@clip-path,'AddToCart')]]");
    // Fashion products use a labelled button, which turns into "Go to cart" once the item is added.
    private static final By ADD_TO_CART_BUTTON = By.xpath("//div[normalize-space(text())='Add to cart']");
    // Short-lived message shown when the cart service rejects the request, as it does with HTTP 429.
    private static final By ADD_TO_CART_ERROR =
            By.xpath("//*[starts-with(normalize-space(),'Add to Cart Failed')]");
    private static final By GO_TO_CART = By.xpath(
            "//div[normalize-space(text())='Go to cart' or normalize-space(text())='GO TO CART']");
    private static final By SELECTED_SIZE =
            By.xpath("//div[normalize-space(text())='Selected Size:']/following-sibling::div[1]");
    private static final By BUY_WITH_EMI = By.xpath("//div[normalize-space(text())='Buy with EMI']");
    private static final By EMI_STARTING_PRICE = By.xpath(
            "//div[normalize-space(text())='Buy with EMI']/following::div[starts-with(normalize-space(text()),'From')][1]");

    public FlipkartProductPage(WebDriver driver) {
        super(driver);
    }

    FlipkartProductPage waitUntilLoaded() {
        waitUntilReady("product name and price", () -> isDisplayed(PRODUCT_NAME) && isDisplayed(PRODUCT_PRICE));
        return this;
    }

    /** Returns the heading text. Flipkart shortens long names, so the "...more" suffix is removed. */
    public String getProductName() {
        return getText(PRODUCT_NAME).replaceAll("\\s*(\\.{3}|…)\\s*more$", "").trim();
    }

    /** Checks model and storage. The heading can be shortened, so storage may also come from the page title. */
    public boolean isVariant(String model, String storage) {
        String name = getProductName();
        String title = driver.getTitle();
        log.info("Product heading: {} | page title: {}", name, title);
        return name.toLowerCase(Locale.ROOT).contains(model.toLowerCase(Locale.ROOT))
                && (containsStorage(name, storage) || containsStorage(title, storage));
    }

    /** Returns the selling price in rupees. */
    public int getProductPrice() {
        return parsePrice(getText(PRODUCT_PRICE));
    }

    /** Flipkart offers the "Buy now" action only while the product is in stock. */
    public boolean isAvailable() {
        return isDisplayed(BUY_NOW);
    }

    /**
     * Adds the product and waits until Flipkart confirms it through the cart badge in the header. Works with
     * both the icon button of electronics and the labelled button of fashion products. Fails immediately,
     * without retrying, when Flipkart rejects the request.
     */
    public FlipkartProductPage addToCart() {
        By button = isDisplayed(ADD_TO_CART_BUTTON) ? ADD_TO_CART_BUTTON : ADD_TO_CART_ICON;
        int previousCount = header().getCartCount();
        waits.forInteractivity(button);
        click(button);
        waits.until("cart badge to increase", d -> {
            if (isPresent(ADD_TO_CART_ERROR)) {
                throw new IllegalStateException("Website restriction: Flipkart rejected the add to cart request "
                        + "('Add to Cart Failed'), most likely because of rate limiting (HTTP 429). "
                        + "Wait a while before running again.");
            }
            return header().getCartCount() > previousCount;
        });
        return this;
    }

    public boolean isGoToCartDisplayed() {
        return isDisplayed(GO_TO_CART);
    }

    public FlipkartCartPage goToCart() {
        header().openCart();
        return new FlipkartCartPage(driver).waitUntilLoaded();
    }

    public boolean hasSize(String size) {
        return isDisplayed(sizeOption(size));
    }

    /** Clicks a size swatch and waits until the page reports it as the selected size. */
    public FlipkartProductPage selectSize(String size) {
        click(sizeOption(size));
        waitUntilReady("size " + size + " to be selected", () -> size.equals(getSelectedSize()));
        log.info("Size selected: {}", size);
        return this;
    }

    /** Returns the size shown after "Selected Size:", or an empty string while none is selected. */
    public String getSelectedSize() {
        return isDisplayed(SELECTED_SIZE) ? getText(SELECTED_SIZE) : "";
    }

    public boolean isBuyWithEmiDisplayed() {
        return isDisplayed(BUY_WITH_EMI);
    }

    /** Returns the monthly amount shown under "Buy with EMI", e.g. "From ₹5,625/m". */
    public String getEmiStartingPrice() {
        return getText(EMI_STARTING_PRICE);
    }

    /**
     * Selects "Buy with EMI". A guest gets the login prompt (see {@link #loginPrompt()}); a logged-in user leaves
     * the page for checkout, so either outcome counts as handled.
     */
    public FlipkartProductPage selectBuyWithEmi() {
        String productUrl = getCurrentUrl();
        scrollToElement(BUY_WITH_EMI);
        click(BUY_WITH_EMI);
        waits.until("Buy with EMI to respond",
                d -> loginPrompt().isDisplayed() || !d.getCurrentUrl().equals(productUrl));
        log.info("Buy with EMI selected, login prompt shown: {}", loginPrompt().isDisplayed());
        return this;
    }

    private static By sizeOption(String size) {
        return By.xpath("//a[contains(@href,'swatchAttr=size')][normalize-space()='" + size + "']");
    }
}
