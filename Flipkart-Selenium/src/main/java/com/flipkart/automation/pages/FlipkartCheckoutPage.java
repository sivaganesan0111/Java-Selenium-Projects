package com.flipkart.automation.pages;

import com.flipkart.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * First checkout step. Guests are stopped by a login panel; delivery and order summary exist only for
 * signed-in users. This class only observes the page and deliberately cannot enter data or submit.
 */
public class FlipkartCheckoutPage extends BasePage {

    private static final By LOGIN_HEADING = By.xpath("//*[normalize-space(text())='Log in to complete your shopping']");
    private static final By LOGIN_PHONE_FIELD = By.cssSelector("input[autocomplete='tel-national']");
    private static final By LOGIN_CONTINUE = By.xpath("//button[normalize-space()='Continue']");
    // Signed-in only: these follow Flipkart's section titles and have not been verified against the live page.
    private static final By DELIVERY_SECTION = By.xpath(
            "//*[translate(normalize-space(text()),'DELIVRYAS','delivryas')='delivery address']");
    private static final By ORDER_SUMMARY = By.xpath(
            "//*[translate(normalize-space(text()),'ORDESUMAY','ordesumay')='order summary']");

    public FlipkartCheckoutPage(WebDriver driver) {
        super(driver);
    }

    FlipkartCheckoutPage waitUntilLoaded() {
        waitUntilReady("the checkout login panel or checkout sections",
                () -> isLoginRequired() || isDeliverySectionDisplayed() || isOrderSummaryDisplayed());
        return this;
    }

    /** Returns whether Flipkart is asking a guest to log in before showing the checkout sections. */
    public boolean isLoginRequired() {
        return isDisplayed(LOGIN_HEADING);
    }

    public boolean isLoginFormDisplayed() {
        return isDisplayed(LOGIN_PHONE_FIELD) && isDisplayed(LOGIN_CONTINUE);
    }

    public boolean isDeliverySectionDisplayed() {
        return isDisplayed(DELIVERY_SECTION);
    }

    public boolean isOrderSummaryDisplayed() {
        return isDisplayed(ORDER_SUMMARY);
    }
}
