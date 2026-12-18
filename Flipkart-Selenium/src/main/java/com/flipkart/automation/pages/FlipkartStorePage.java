package com.flipkart.automation.pages;

import com.flipkart.automation.base.BasePage;
import java.util.Locale;
import java.util.Set;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * A Flipkart store page, such as the Mobiles store or a brand store like Motorola. Store pages are made of
 * brand tiles and promotional banners, so the same Page Object serves every store.
 */
public class FlipkartStorePage extends BasePage {

    private static final By STORE_TILES = By.cssSelector("a img");

    public FlipkartStorePage(WebDriver driver) {
        super(driver);
    }

    FlipkartStorePage waitUntilLoaded() {
        waitUntilReady("store tiles", () -> isPresent(STORE_TILES));
        log.info("Store opened: {}", getCurrentUrl());
        return this;
    }

    /** True when the current store URL names the given store or brand, e.g. /motorola-bau-at-store. */
    public boolean isStoreOf(String name) {
        return getCurrentUrl().toLowerCase(Locale.ROOT).contains(name.trim().toLowerCase(Locale.ROOT).replaceAll("\\s+", "-"));
    }

    public boolean isBrandDisplayed(String brand) {
        return isPresent(brandTile(brand));
    }

    /** Opens a brand store from its tile. Tile labels vary in case ("motorola"), so the match ignores case. */
    public FlipkartStorePage openBrand(String brand) {
        By tile = brandTile(brand);
        waitUntilReady("brand tile '" + brand + "'", () -> isPresent(tile));
        scrollToElement(tile);
        clickAndWaitForNavigation(tile, brand + " store to open");
        return new FlipkartStorePage(driver).waitUntilLoaded();
    }

    public boolean isBannerDisplayed(String imageSrc) {
        return isPresent(banner(imageSrc));
    }

    /**
     * Opens the product promoted by the banner whose image has the given src. Only the image ID is compared
     * (2c64b96cf02b62e6 in .../image/2c64b96cf02b62e6.jpg?q=90), because Flipkart serves the same image from
     * different CDN hosts and sizes. Works whether the product opens in this tab or a new one.
     */
    public FlipkartProductPage openBanner(String imageSrc) {
        By banner = banner(imageSrc);
        waitUntilReady("banner " + imageId(imageSrc), () -> isPresent(banner));
        Set<String> knownWindows = driver.getWindowHandles();
        String previousUrl = getCurrentUrl();
        scrollToElement(banner);
        click(banner);
        waits.until("banner product to open", d ->
                d.getWindowHandles().size() > knownWindows.size() || !d.getCurrentUrl().equals(previousUrl));
        if (driver.getWindowHandles().size() > knownWindows.size()) {
            switchToWindow(knownWindows);
        }
        return new FlipkartProductPage(driver).waitUntilLoaded();
    }

    private static By brandTile(String brand) {
        return By.xpath("//a[" + textEqualsIgnoreCase(brand) + "]");
    }

    private static By banner(String imageSrc) {
        return By.xpath("//a[.//img[contains(@src,'/" + imageId(imageSrc) + ".')]]");
    }

    /** Returns the file name of the image without its extension and query string. */
    static String imageId(String imageSrc) {
        String path = imageSrc.split("[?#]")[0];
        String file = path.substring(path.lastIndexOf('/') + 1);
        int dot = file.lastIndexOf('.');
        String id = dot > 0 ? file.substring(0, dot) : file;
        if (id.isBlank()) {
            throw new IllegalArgumentException("No image file name in banner src: " + imageSrc);
        }
        return id;
    }
}
