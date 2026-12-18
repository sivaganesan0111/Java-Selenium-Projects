package com.flipkart.automation.components;

import com.flipkart.automation.base.BaseComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;

/**
 * Header shown on every Flipkart page: the search field and the cart link with its item count badge.
 * Pages return the page that an action leads to, so this component only performs the action.
 */
public class HeaderComponent extends BaseComponent {

    private static final By SEARCH_FIELD = By.name("q");
    private static final By CART_LINK = By.cssSelector("a[title='Cart']");
    private static final By CART_BADGE = By.xpath("//a[@title='Cart']//span[number(normalize-space(text())) > 0]");

    public HeaderComponent(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return isDisplayed(SEARCH_FIELD) && isDisplayed(CART_LINK);
    }

    public boolean isSearchFieldDisplayed() {
        return isDisplayed(SEARCH_FIELD);
    }

    /** Types the exact term and submits it with Enter, which works regardless of any open suggestion list. */
    public void submitSearch(String searchTerm) {
        sendKeys(SEARCH_FIELD, searchTerm);
        waits.until("search to be submitted", d -> {
            d.findElement(SEARCH_FIELD).sendKeys(Keys.ENTER);
            return true;
        });
    }

    /** Returns the number shown on the cart icon, or zero when there is no badge. Never waits for a badge. */
    public int getCartCount() {
        return waits.until("cart badge to be readable", d -> d.findElements(CART_BADGE).stream()
                .findFirst()
                .map(badge -> badge.getText().trim())
                .filter(text -> text.matches("\\d+"))
                .map(Integer::parseInt)
                .orElse(0));
    }

    public void openCart() {
        click(CART_LINK);
    }
}
