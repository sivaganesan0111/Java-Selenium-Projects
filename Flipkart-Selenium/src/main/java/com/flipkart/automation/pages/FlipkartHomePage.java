package com.flipkart.automation.pages;

import com.flipkart.automation.base.BasePage;
import com.flipkart.automation.config.ConfigReader;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Flipkart landing page: the login popup, the category bar and the entry point for searches. */
public class FlipkartHomePage extends BasePage {

    private static final Duration POPUP_TIMEOUT = Duration.ofSeconds(5);
    private static final By LOGIN_POPUP_CLOSE = By.xpath("//span[@role='button' and normalize-space()='✕']");

    public FlipkartHomePage(WebDriver driver) {
        super(driver);
    }

    /** Opens the configured base URL and dismisses the login popup when Flipkart shows it. */
    public FlipkartHomePage open() {
        navigateTo(ConfigReader.get("baseUrl"));
        waitUntilReady("homepage search field", () -> header().isSearchFieldDisplayed());
        closeLoginPopupIfDisplayed();
        return this;
    }

    public boolean isLoaded() {
        return header().isDisplayed();
    }

    public boolean isLoginPopupDisplayed() {
        return isDisplayed(LOGIN_POPUP_CLOSE);
    }

    /** Searches for exactly the given term. */
    public FlipkartSearchResultsPage searchFor(String searchTerm) {
        header().submitSearch(searchTerm);
        return new FlipkartSearchResultsPage(driver).waitUntilLoaded();
    }

    /** Opens the Fashion store from the category bar. */
    public FlipkartFashionPage openFashion() {
        clickCategory("Fashion");
        return new FlipkartFashionPage(driver).waitUntilLoaded();
    }

    /** Opens a store from the category bar by its label, e.g. "Mobiles". */
    public FlipkartStorePage openCategory(String category) {
        clickCategory(category);
        return new FlipkartStorePage(driver).waitUntilLoaded();
    }

    /** The login popup can appear late, so it is checked again before clicking a category. */
    private void clickCategory(String category) {
        if (isLoginPopupDisplayed()) {
            closeLoginPopupIfDisplayed();
        }
        clickAndWaitForNavigation(By.xpath("//a[.//*[normalize-space(text())='" + category + "']]"),
                category + " store to open");
    }

    private void closeLoginPopupIfDisplayed() {
        if (waits.isVisibleWithin(LOGIN_POPUP_CLOSE, POPUP_TIMEOUT)) {
            click(LOGIN_POPUP_CLOSE);
            waits.until("login popup to close", d -> !isLoginPopupDisplayed());
            log.info("Login popup dismissed");
        }
    }
}
