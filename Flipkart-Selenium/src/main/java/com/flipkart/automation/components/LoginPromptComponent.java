package com.flipkart.automation.components;

import com.flipkart.automation.base.BaseComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * "Log in to complete your shopping" panel, which Flipkart shows a guest who starts checkout or Buy with EMI.
 * The tests never log in, so this component only observes the panel and cannot enter data or submit.
 */
public class LoginPromptComponent extends BaseComponent {

    private static final By HEADING = By.xpath("//*[normalize-space(text())='Log in to complete your shopping']");
    private static final By PHONE_FIELD = By.cssSelector("input[autocomplete='tel-national']");
    private static final By CONTINUE = By.xpath("//button[normalize-space()='Continue']");

    public LoginPromptComponent(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return isDisplayed(HEADING);
    }

    /** Whether the phone number field and its Continue button are shown. */
    public boolean isFormDisplayed() {
        return isDisplayed(PHONE_FIELD) && isDisplayed(CONTINUE);
    }
}
