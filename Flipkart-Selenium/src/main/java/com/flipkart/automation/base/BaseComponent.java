package com.flipkart.automation.base;

import com.flipkart.automation.utilities.ElementUtils;
import com.flipkart.automation.utilities.WaitUtils;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchWindowException;
import org.openqa.selenium.WebDriver;

/**
 * Synchronized browser interactions shared by Page Objects and by components, the UI parts that appear on
 * many pages such as the header. Every interaction re-locates its element, so re-renders are tolerated.
 */
public abstract class BaseComponent {

    private static final Pattern PRICE = Pattern.compile("₹\\s*([\\d,]+)");
    private static final List<String> BLOCKED_PAGE_TITLES =
            List.of("access denied", "recaptcha", "are you a human", "site is overloaded");
    private static final By ERROR_PAGE = By.xpath("//*[starts-with(normalize-space(text()),'Something went wrong')]");

    protected final Logger log = LogManager.getLogger(getClass());
    protected final WebDriver driver;
    protected final WaitUtils waits;
    private final ElementUtils elements;

    protected BaseComponent(WebDriver driver) {
        this.driver = driver;
        this.waits = new WaitUtils(driver);
        this.elements = new ElementUtils(driver, waits);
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

    /** Immediate check that never waits, so it is safe inside a wait condition. */
    protected boolean isDisplayed(By locator) {
        return elements.isDisplayed(locator);
    }

    /** Immediate check for an element in the DOM, visible or not. */
    protected boolean isPresent(By locator) {
        return !driver.findElements(locator).isEmpty();
    }

    protected void waitForVisibility(By locator) {
        waits.forVisibility(locator);
    }

    protected void selectDropdownOption(By locator, String optionText) {
        elements.selectByVisibleText(locator, optionText);
    }

    protected void scrollToElement(By locator) {
        elements.scrollTo(locator);
    }

    /** Waits for a page to be ready, failing immediately when Flipkart shows a block or error page instead. */
    protected void waitUntilReady(String description, BooleanSupplier ready) {
        waits.until(description, d -> {
            failIfBlocked();
            if (isDisplayed(ERROR_PAGE)) {
                throw new IllegalStateException("Flipkart error page 'Something went wrong', possibly caused by "
                        + "rate limiting, at " + driver.getCurrentUrl());
            }
            return ready.getAsBoolean();
        });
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

    /** Clicks an element and waits for the URL to change, as a link to another page does. */
    protected void clickAndWaitForNavigation(By locator, String description) {
        String previousUrl = driver.getCurrentUrl();
        click(locator);
        waits.until(description, d -> !d.getCurrentUrl().equals(previousUrl));
    }

    /** Extracts the first rupee amount from text such as {@code ₹1,308}. */
    protected int parsePrice(String text) {
        Matcher matcher = PRICE.matcher(text);
        if (!matcher.find()) {
            throw new IllegalStateException("No price found in text: " + text);
        }
        return Integer.parseInt(matcher.group(1).replace(",", ""));
    }

    /** Matches a storage size in product text regardless of spacing, so {@code 256GB} also finds {@code 256 GB}. */
    protected static boolean containsStorage(String text, String storage) {
        String size = storage.replaceAll("\\s+", "").replaceAll("(?<=\\d)(?=\\D)", "\\\\s*");
        return Pattern.compile("(?<!\\d)" + size + "\\b(?!\\s*RAM)", Pattern.CASE_INSENSITIVE).matcher(text).find();
    }

    /** XPath predicate that compares an element's text with a value, ignoring case. */
    protected static String textEqualsIgnoreCase(String value) {
        return "translate(normalize-space(),'ABCDEFGHIJKLMNOPQRSTUVWXYZ','abcdefghijklmnopqrstuvwxyz')='"
                + value.trim().toLowerCase(Locale.ROOT) + "'";
    }

    /** Reports anti-automation and overload pages as such, instead of as a misleading locator failure. */
    protected void failIfBlocked() {
        String title = driver.getTitle();
        if (title != null && BLOCKED_PAGE_TITLES.stream().anyMatch(title.toLowerCase(Locale.ROOT)::contains)) {
            throw new IllegalStateException("Website restriction: Flipkart returned '"
                    + title + "' at " + driver.getCurrentUrl());
        }
    }
}
