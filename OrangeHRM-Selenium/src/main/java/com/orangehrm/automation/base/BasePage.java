package com.orangehrm.automation.base;

import com.orangehrm.automation.utilities.ElementUtils;
import com.orangehrm.automation.utilities.WaitUtils;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

/** Browser interactions shared by all Page Objects. */
public abstract class BasePage {

    private static final List<String> BLOCKED_PAGE_TITLES =
            List.of("access denied", "recaptcha", "are you a human", "site is overloaded");

    protected final Logger log = LogManager.getLogger(getClass());
    protected final WebDriver driver;
    protected final WaitUtils waits;
    private final ElementUtils elements;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.waits = new WaitUtils(driver);
        this.elements = new ElementUtils(driver, waits);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    protected void navigateTo(String url) {
        log.info("Navigate to {}", url);
        driver.get(url);
        failIfBlocked();
    }

    protected void click(By locator) {
        elements.click(locator);
    }

    protected void sendKeys(By locator, CharSequence text) {
        elements.sendKeys(locator, text);
    }

    protected String getText(By locator) {
        return elements.getText(locator);
    }

    protected boolean isDisplayed(By locator) {
        return elements.isDisplayed(locator);
    }

    protected WebElement waitForVisibility(By locator) {
        return waits.forVisibility(locator);
    }

    protected WebElement waitForClickability(By locator) {
        return waits.forClickability(locator);
    }

    protected WebElement waitForElementPresent(By locator) {
        return waits.forPresence(locator);
    }

    /** Waits for a page to be ready, failing immediately when the site shows a block page instead. */
    protected void waitUntilReady(String description, BooleanSupplier ready) {
        waits.until(description, d -> {
            failIfBlocked();
            return ready.getAsBoolean();
        });
    }

    protected void selectDropdownOption(By locator, String optionText) {
        elements.selectByVisibleText(locator, optionText);
    }

    protected void scrollToElement(By locator) {
        elements.scrollTo(locator);
    }

    /**
     * Switches to the tab opened since {@code knownWindows} was recorded and waits for it to load.
     * The Page Object of the new tab must then call {@link #waitUntilReady}, which detects block pages.
     *
     * @param knownWindows window handles that existed before the action that opened the tab
     */
    protected void switchToWindow(Set<String> knownWindows) {
        String newWindow = waits.until("a new browser tab to open", d -> d.getWindowHandles().stream()
                .filter(handle -> !knownWindows.contains(handle))
                .findFirst()
                .orElse(null));
        try {
            driver.switchTo().window(newWindow);
        } catch (NoSuchWindowException e) {
            throw new IllegalStateException("The new browser tab closed before it could be used", e);
        }
        waits.forPageLoad();
        log.info("Switched to new tab: {}", driver.getTitle());
    }

    /** Reports anti-automation and overload pages as such, instead of as a misleading locator failure. */
    private void failIfBlocked() {
        String title = driver.getTitle();
        if (title != null && BLOCKED_PAGE_TITLES.stream().anyMatch(title.toLowerCase(Locale.ROOT)::contains)) {
            throw new IllegalStateException("Website restriction: the site returned '"
                    + title + "' at " + driver.getCurrentUrl());
        }
    }
}
