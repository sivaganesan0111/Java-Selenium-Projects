package com.orangehrm.automation.utilities;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.Select;

/** Synchronized element interactions built on {@link WaitUtils}. */
public class ElementUtils {

    private static final Logger LOG = LogManager.getLogger(ElementUtils.class);

    private final WebDriver driver;
    private final WaitUtils waits;

    public ElementUtils(WebDriver driver, WaitUtils waits) {
        this.driver = driver;
        this.waits = waits;
    }

    /** Performs a native click once the element is clickable and no longer covered. */
    public void click(By locator) {
        LOG.info("Click {}", locator);
        waits.forClickability(locator);
        waits.until("element to accept a click: " + locator, d -> {
            d.findElement(locator).click();
            return true;
        });
    }

    /** Replaces the content of an input field. */
    public void sendKeys(By locator, CharSequence text) {
        LOG.info("Type '{}' into {}", text, locator);
        waits.forClickability(locator);
        waits.until("text to be typed into " + locator, d -> {
            WebElement element = d.findElement(locator);
            element.clear();
            element.sendKeys(text);
            return true;
        });
    }

    public String getText(By locator) {
        return waits.until("text of " + locator, d -> {
            WebElement element = d.findElement(locator);
            return element.isDisplayed() ? element.getText().trim() : null;
        });
    }

    /** Immediate visibility check; never waits and never throws for a missing element. */
    public boolean isDisplayed(By locator) {
        try {
            return driver.findElement(locator).isDisplayed();
        } catch (NoSuchElementException | StaleElementReferenceException e) {
            return false;
        }
    }

    public void selectByVisibleText(By locator, String optionText) {
        LOG.info("Select '{}' in {}", optionText, locator);
        new Select(waits.forClickability(locator)).selectByVisibleText(optionText);
    }

    public void scrollTo(By locator) {
        new Actions(driver).scrollToElement(waits.forPresence(locator)).perform();
    }
}
