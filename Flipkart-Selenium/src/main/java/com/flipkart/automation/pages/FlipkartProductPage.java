package com.flipkart.automation.pages;

import com.flipkart.automation.base.BasePage;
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
    private static final By CART_BADGE = By.xpath("//a[@title='Cart']//span[number(normalize-space(text())) > 0]");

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

    /** Returns the selling price in rupees. */
    public int getProductPrice() {
        return parsePrice(getText(PRODUCT_PRICE));
    }

    /** Flipkart offers the "Buy now" action only while the product is in stock. */
    public boolean isAvailable() {
        return isDisplayed(BUY_NOW);
    }

    /** Adds the product and waits until Flipkart confirms it through the cart badge in the header. */
    public FlipkartProductPage addToCart() {
        int previousCount = getCartCount();
        waits.forInteractivity(ADD_TO_CART);
        click(ADD_TO_CART);
        waits.until("cart badge to increase", d -> readCartCount() > previousCount);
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
