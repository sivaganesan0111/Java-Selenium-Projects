package com.flipkart.automation.pages;

import com.flipkart.automation.base.BasePage;
import com.flipkart.automation.config.ConfigReader;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;

/** Flipkart landing page: login popup and product search. */
public class FlipkartHomePage extends BasePage {

    private static final Duration POPUP_TIMEOUT = Duration.ofSeconds(5);

    private static final By SEARCH_FIELD = By.name("q");
    private static final By LOGIN_POPUP_CLOSE = By.xpath("//span[@role='button' and normalize-space()='✕']");
    private static final By FASHION_TAB = By.xpath("//a[.//*[normalize-space(text())='Fashion']]");

    public FlipkartHomePage(WebDriver driver) {
        super(driver);
    }

    /** Opens the configured base URL and dismisses the login popup when Flipkart shows it. */
    public FlipkartHomePage open() {
        navigateTo(ConfigReader.get("baseUrl"));
        waitUntilReady("homepage search field", () -> isDisplayed(SEARCH_FIELD));
        closeLoginPopupIfDisplayed();
        return this;
    }

    public boolean isLoaded() {
        return isDisplayed(SEARCH_FIELD) && isDisplayed(CART_LINK);
    }

    public boolean isLoginPopupDisplayed() {
        return isDisplayed(LOGIN_POPUP_CLOSE);
    }

    public String getTitle() {
        return driver.getTitle();
    }

    /** Searches for exactly the given term. Enter submits it regardless of any open suggestion list. */
    public FlipkartSearchResultsPage searchFor(String searchTerm) {
        sendKeys(SEARCH_FIELD, searchTerm);
        waits.until("search to be submitted", d -> {
            d.findElement(SEARCH_FIELD).sendKeys(Keys.ENTER);
            return true;
        });
        return new FlipkartSearchResultsPage(driver).waitUntilLoaded();
    }

    /** Opens the Fashion store from the category bar. The login popup can appear late, so it is checked again. */
    public FlipkartFashionPage openFashion() {
        if (isLoginPopupDisplayed()) {
            closeLoginPopupIfDisplayed();
        }
        click(FASHION_TAB);
        return new FlipkartFashionPage(driver).waitUntilLoaded();
    }

    private void closeLoginPopupIfDisplayed() {
        if (waits.isVisibleWithin(LOGIN_POPUP_CLOSE, POPUP_TIMEOUT)) {
            click(LOGIN_POPUP_CLOSE);
            waits.until("login popup to close", d -> !isLoginPopupDisplayed());
            log.info("Login popup dismissed");
        }
    }
}
