package com.flipkart.automation.pages;

import com.flipkart.automation.base.BasePage;
import java.util.List;
import java.util.Locale;
import java.util.stream.IntStream;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/**
 * Shopping cart. The markup has no ids or data attributes for cart lines, so a line is defined as the
 * smallest block that contains both a quantity selector and a Remove action.
 */
public class FlipkartCartPage extends BasePage {

    private static final String QUANTITY = "//div[starts-with(normalize-space(text()),'Qty:')]";
    private static final String REMOVE = "//div[normalize-space(text())='Remove']";
    private static final String CART_LINE = QUANTITY + "/ancestor::div[." + REMOVE + "][1]";

    private static final By CART_LINES = By.xpath(CART_LINE);
    private static final By EMPTY_CART = By.xpath(
            "//div[normalize-space(text())='Missing Cart items?' or normalize-space(text())='Your cart is empty!']");
    private static final By PRICE_DETAILS = By.xpath("//div[normalize-space(text())='Price Details']");
    // Flipkart serves two cart layouts, labelled "Place Order" and "Place order".
    private static final By PLACE_ORDER = By.xpath(
            "//div[normalize-space(text())='Place Order' or normalize-space(text())='Place order']");

    public FlipkartCartPage(WebDriver driver) {
        super(driver);
    }

    FlipkartCartPage waitUntilLoaded() {
        waitUntilReady("cart lines or the empty cart message",
                () -> !driver.findElements(CART_LINES).isEmpty() || isDisplayed(EMPTY_CART));
        return this;
    }

    public boolean containsProduct(String productName) {
        return waits.until("cart lines to be readable", d -> findLine(productName)) > 0;
    }

    /** Checks that the cart line of the product also shows the given storage size. */
    public boolean containsVariant(String productName, String storage) {
        return containsProduct(productName)
                && containsStorage(getText(waitForLine(productName, "")), storage);
    }

    public boolean isEmpty() {
        return driver.findElements(CART_LINES).isEmpty() && isDisplayed(EMPTY_CART);
    }

    public boolean isPriceSummaryDisplayed() {
        return isDisplayed(PRICE_DETAILS);
    }

    /** Returns the selling price, in rupees, of the whole line (unit price multiplied by quantity). */
    public int getProductPrice(String productName) {
        return waits.until("price of '" + productName + "'", d -> readPrice(productName));
    }

    public int getQuantity(String productName) {
        return waits.until("quantity of '" + productName + "'", d -> readQuantity(productName));
    }

    /**
     * Selects a quantity listed in the dropdown and waits until the cart shows it with a recalculated price.
     *
     * @return false when Flipkart does not offer that quantity for the product
     * @throws IllegalArgumentException when the quantity is only reachable through the "more" option
     */
    public boolean updateQuantity(String productName, int quantity) {
        if (getQuantity(productName) == quantity) {
            return true;
        }
        int previousPrice = getProductPrice(productName);
        click(waitForLine(productName, QUANTITY));
        waitForVisibility(waitForLine(productName, optionXpath("1")));
        By option = waitForLine(productName, optionXpath(String.valueOf(quantity)));
        if (!isDisplayed(option)) {
            if (isDisplayed(waitForLine(productName, optionXpath("more")))) {
                throw new IllegalArgumentException("Quantity " + quantity
                        + " is not listed directly in the dropdown. Set cart.updatedQuantity to a listed value.");
            }
            return false;
        }
        click(option);
        waits.until("quantity " + quantity + " with a recalculated price", d -> {
            Integer currentQuantity = readQuantity(productName);
            Integer currentPrice = readPrice(productName);
            return currentQuantity != null && currentQuantity == quantity
                    && currentPrice != null && currentPrice != previousPrice;
        });
        return true;
    }

    public FlipkartCartPage removeProduct(String productName) {
        click(waitForLine(productName, REMOVE));
        waits.until("'" + productName + "' to leave the cart", d -> findLine(productName) == 0);
        return waitUntilLoaded();
    }

    /** Starts checkout. This never places an order: Flipkart asks for login, address and payment first. */
    public FlipkartCheckoutPage proceedToCheckout() {
        click(PLACE_ORDER);
        return new FlipkartCheckoutPage(driver).waitUntilLoaded();
    }

    private String optionXpath(String label) {
        return "//div[normalize-space(text())='" + label + "']";
    }

    private By waitForLine(String productName, String relativeXpath) {
        return waits.until("'" + productName + "' in the cart", d -> inLine(productName, relativeXpath));
    }

    // The methods below read the current state without waiting, so they are safe to use inside a wait.

    private Integer readQuantity(String productName) {
        String digits = driver.findElement(inLine(productName, QUANTITY)).getText().replaceAll("\\D", "");
        return digits.isEmpty() ? null : Integer.valueOf(digits);
    }

    private Integer readPrice(String productName) {
        By prices = inLine(productName, "//div[starts-with(normalize-space(text()),'₹')]");
        return driver.findElements(prices).stream()
                .filter(price -> !price.getCssValue("text-decoration-line").contains("line-through"))
                .map(WebElement::getText)
                .map(this::parsePrice)
                .findFirst()
                .orElse(null);
    }

    private By inLine(String productName, String relativeXpath) {
        int line = findLine(productName);
        if (line == 0) {
            throw new NoSuchElementException("'" + productName + "' is not in the cart");
        }
        return By.xpath("(" + CART_LINE + ")[" + line + "]" + relativeXpath);
    }

    /** Returns the one-based position of the product among the cart lines, or zero when it is absent. */
    private int findLine(String productName) {
        String expected = productName.toLowerCase(Locale.ROOT);
        List<WebElement> lines = driver.findElements(CART_LINES);
        return IntStream.range(0, lines.size())
                .filter(index -> lines.get(index).getText().toLowerCase(Locale.ROOT).contains(expected))
                .map(index -> index + 1)
                .findFirst()
                .orElse(0);
    }
}
