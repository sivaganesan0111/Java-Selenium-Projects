package com.flipkart.automation.pages;

import com.flipkart.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Fashion store opened from the homepage category bar. Its category tiles lead to product listings. */
public class FlipkartFashionPage extends BasePage {

    // The tile is labelled "Shirts,tees"; matching both words tolerates spacing and "&" variations.
    private static final By SHIRTS_AND_TEES_TILE = By.xpath("//a[.//*["
            + "contains(translate(normalize-space(text()),'SHIRTE','shirte'),'shirts') and "
            + "contains(translate(normalize-space(text()),'SHIRTE','shirte'),'tees')]]");

    public FlipkartFashionPage(WebDriver driver) {
        super(driver);
    }

    FlipkartFashionPage waitUntilLoaded() {
        waitUntilReady("Fashion store with the Shirts & Tees tile", this::isShirtsAndTeesDisplayed);
        log.info("Fashion store opened: {}", getCurrentUrl());
        return this;
    }

    public boolean isShirtsAndTeesDisplayed() {
        return isDisplayed(SHIRTS_AND_TEES_TILE);
    }

    public FlipkartFashionListingPage openShirtsAndTees() {
        scrollToElement(SHIRTS_AND_TEES_TILE);
        click(SHIRTS_AND_TEES_TILE);
        return new FlipkartFashionListingPage(driver).waitUntilLoaded();
    }
}
