package com.flipkart.automation.base;

import com.flipkart.automation.components.HeaderComponent;
import com.flipkart.automation.components.LoginPromptComponent;
import org.openqa.selenium.WebDriver;

/**
 * A whole Flipkart page. Besides the shared interactions of {@link BaseComponent}, every page gives access to
 * the components that Flipkart shows on any page: the header and the login prompt.
 */
public abstract class BasePage extends BaseComponent {

    protected BasePage(WebDriver driver) {
        super(driver);
    }

    /** Search field and cart of the header, which every page shares. */
    public HeaderComponent header() {
        return new HeaderComponent(driver);
    }

    /** Login prompt that Flipkart shows a guest before checkout or EMI. */
    public LoginPromptComponent loginPrompt() {
        return new LoginPromptComponent(driver);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getTitle() {
        return driver.getTitle();
    }

    protected void navigateTo(String url) {
        log.info("Navigate to {}", url);
        driver.get(url);
        failIfBlocked();
    }
}
