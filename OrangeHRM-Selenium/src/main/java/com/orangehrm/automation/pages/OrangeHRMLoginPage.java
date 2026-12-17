package com.orangehrm.automation.pages;

import com.orangehrm.automation.base.BasePage;
import com.orangehrm.automation.config.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** OrangeHRM login form and the Dashboard heading that confirms a successful login. */
public class OrangeHRMLoginPage extends BasePage {

    private static final By USERNAME_FIELD = By.name("username");
    private static final By PASSWORD_FIELD = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    // Every page shows its module name in this heading, so the Dashboard check also matches the text.
    private static final By MODULE_HEADING = By.cssSelector("header h6");
    private static final By DASHBOARD_HEADING = By.xpath("//header//h6[normalize-space()='Dashboard']");

    public OrangeHRMLoginPage(WebDriver driver) {
        super(driver);
    }

    /** Opens the configured login URL and waits for the form. */
    public OrangeHRMLoginPage openLoginPage() {
        navigateTo(ConfigReader.get("orangehrm.loginUrl"));
        waitUntilReady("OrangeHRM login form", this::isLoginPageDisplayed);
        return this;
    }

    public OrangeHRMLoginPage enterUsername(String username) {
        typeCredential(USERNAME_FIELD, username);
        return this;
    }

    public OrangeHRMLoginPage enterPassword(String password) {
        typeCredential(PASSWORD_FIELD, password);
        return this;
    }

    public OrangeHRMLoginPage clickLogin() {
        click(LOGIN_BUTTON);
        return this;
    }

    public boolean isLoginPageDisplayed() {
        return isDisplayed(USERNAME_FIELD) && isDisplayed(PASSWORD_FIELD) && isDisplayed(LOGIN_BUTTON);
    }

    /** Waits up to the explicit timeout for the Dashboard heading. */
    public boolean isDashboardDisplayed() {
        return waits.isVisibleWithin(DASHBOARD_HEADING, ConfigReader.getSeconds("explicitWait"));
    }

    public String getDashboardHeading() {
        return getText(MODULE_HEADING);
    }

    /** Types without the shared sendKeys helper, because that helper writes the typed text to the log. */
    private void typeCredential(By field, String value) {
        log.info("Type a hidden value into {}", field);
        waitForClickability(field);
        waits.until("credential to be typed into " + field, d -> {
            WebElement element = d.findElement(field);
            element.clear();
            element.sendKeys(value);
            return true;
        });
    }
}
