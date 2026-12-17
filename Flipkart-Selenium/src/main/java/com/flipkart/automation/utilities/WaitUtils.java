package com.flipkart.automation.utilities;

import com.flipkart.automation.config.ConfigReader;
import java.time.Duration;
import java.util.List;
import java.util.function.Function;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Explicit waits. Elements are always re-located from their {@link By}, so re-renders are tolerated. */
public class WaitUtils {

    private final WebDriver driver;
    private final Duration defaultTimeout;

    public WaitUtils(WebDriver driver) {
        this.driver = driver;
        this.defaultTimeout = ConfigReader.getSeconds("explicitWait");
    }

    public WebElement forVisibility(By locator) {
        return newWait(defaultTimeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    public WebElement forClickability(By locator) {
        return newWait(defaultTimeout).until(ExpectedConditions.elementToBeClickable(locator));
    }

    public WebElement forPresence(By locator) {
        return newWait(defaultTimeout).until(ExpectedConditions.presenceOfElementLocated(locator));
    }

    /** Waits until the document, including one in a newly opened tab, has finished loading. */
    public void forPageLoad() {
        newWait(ConfigReader.getSeconds("pageLoadTimeout"))
                .withMessage("page to finish loading")
                .until(d -> "complete".equals(((JavascriptExecutor) d).executeScript("return document.readyState")));
    }

    /**
     * Waits until React has taken over a server-rendered element. Before that the element is visible and
     * clickable, but has no event handlers yet, so a click would be silently lost.
     */
    public void forInteractivity(By locator) {
        until("React to attach to " + locator, d -> (Boolean) ((JavascriptExecutor) d).executeScript(
                "return Object.keys(arguments[0]).some(key => key.startsWith('__react'));",
                d.findElement(locator)));
    }

    /**
     * Waits for a custom condition. Stale elements and temporarily covered elements are re-evaluated
     * until the explicit timeout expires; the last such exception is kept as the failure cause.
     */
    public <T> T until(String description, Function<WebDriver, T> condition) {
        return newWait(defaultTimeout)
                .ignoreAll(List.of(StaleElementReferenceException.class, ElementClickInterceptedException.class))
                .withMessage(description)
                .until(condition);
    }

    /** Returns whether an optional element becomes visible within the given time. */
    public boolean isVisibleWithin(By locator, Duration timeout) {
        try {
            newWait(timeout).until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private WebDriverWait newWait(Duration timeout) {
        return new WebDriverWait(driver, timeout);
    }
}
