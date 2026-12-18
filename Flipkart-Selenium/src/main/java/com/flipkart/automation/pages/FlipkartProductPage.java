package com.flipkart.automation.pages;

import com.flipkart.automation.base.BasePage;
import java.util.Locale;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Product details page. */
public class FlipkartProductPage extends BasePage {

    private static final By PRODUCT_NAME = By.tagName("h1");
    private static final By PRODUCT_PRICE =
            By.xpath("(//h1/following::div[starts-with(normalize-space(text()),'₹')])[1]");
    private static final By BUY_NOW = By.xpath("//div[normalize-space(text())='Buy now']");
    // The button is an icon without any label; its SVG clip path is the only semantic hook.
    private static final By ADD_TO_CART =
            By.xpath("//*[name()='svg'][.//*[contains(@clip-path,'AddToCart')]]");
    // Short-lived message shown when the cart service rejects the request, as it does with HTTP 429.
    private static final By ADD_TO_CART_ERROR =
            By.xpath("//*[starts-with(normalize-space(),'Add to Cart Failed')]");
    private static final By CART_BADGE = By.xpath("//a[@title='Cart']//span[number(normalize-space(text())) > 0]");
    // Fashion pages use a labelled button, which turns into "Go to cart" once the item is added.
    private static final By ADD_TO_CART_BUTTON = By.xpath("//div[normalize-space(text())='Add to cart']");
    private static final By GO_TO_CART = By.xpath(
            "//div[normalize-space(text())='Go to cart' or normalize-space(text())='GO TO CART']");
    private static final By SELECTED_SIZE =
            By.xpath("//div[normalize-space(text())='Selected Size:']/following-sibling::div[1]");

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
     * Adds the product and waits until Flipkart confirms it through the cart badge in the header. Fails
     * immediately, without retrying, when Flipkart rejects the request.
     */
    public FlipkartProductPage addToCart() {
        return addToCartWith(ADD_TO_CART);
    }

    /** Adds the selected size with the labelled "Add to cart" button that fashion products use. */
    public FlipkartProductPage addSelectedSizeToCart() {
        return addToCartWith(ADD_TO_CART_BUTTON);
    }

    public boolean isGoToCartDisplayed() {
        return isDisplayed(GO_TO_CART);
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

    private static By sizeOption(String size) {
        return By.xpath("//a[contains(@href,'swatchAttr=size')][normalize-space()='" + size + "']");
    }

    private FlipkartProductPage addToCartWith(By button) {
        int previousCount = getCartCount();
        waits.forInteractivity(button);
        click(button);
        waits.until("cart badge to increase", d -> {
            if (!d.findElements(ADD_TO_CART_ERROR).isEmpty()) {
                throw new IllegalStateException("Website restriction: Flipkart rejected the add to cart request "
                        + "('Add to Cart Failed'), most likely because of rate limiting (HTTP 429). "
                        + "Wait a while before running again.");
            }
            return readCartCount() > previousCount;
        });

        return this;
    }

    /** Returns the number shown on the cart icon, or zero when there is no badge. */
    public int getCartCount() {
        return waits.until("cart badge to be readable", d -> readCartCount());
    }

    private int readCartCount() {
        return driver.findElements(CART_BADGE).stream()
                .findFirst()
                .map(badge -> badge.getText().trim())
                .filter(text -> text.matches("\\d+"))
                .map(Integer::parseInt)
                .orElse(0);
    }

    public FlipkartCartPage goToCart() {
        click(CART_LINK);
        return new FlipkartCartPage(driver).waitUntilLoaded();
    }
}
