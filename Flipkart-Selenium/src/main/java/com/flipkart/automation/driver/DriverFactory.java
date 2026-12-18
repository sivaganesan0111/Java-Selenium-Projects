package com.flipkart.automation.driver;

import com.flipkart.automation.config.ConfigReader;
import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.util.Locale;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;

/**
 * Creates configured browser instances: locally through Selenium Manager, or on a Selenium Grid when
 * {@code gridUrl} is set.
 */
public final class DriverFactory {

    private static final Logger LOG = LogManager.getLogger(DriverFactory.class);
    private static final int WINDOW_WIDTH = 1920;
    private static final int WINDOW_HEIGHT = 1080;
    private static final String WINDOW_SIZE = "--window-size=" + WINDOW_WIDTH + "," + WINDOW_HEIGHT;

    private DriverFactory() {
    }

    /** Builds a driver for the configured {@code browser}, {@code headless} and {@code gridUrl} settings. */
    public static WebDriver createDriver() {
        String browser = ConfigReader.get("browser").toLowerCase(Locale.ROOT);
        boolean headless = ConfigReader.getBoolean("headless");
        Optional<String> gridUrl = ConfigReader.find("gridUrl");
        LOG.info("Starting browser: {} (headless={}, grid={})", browser, headless, gridUrl.orElse("none"));

        Capabilities options = options(browser, headless);
        WebDriver driver = gridUrl.isPresent()
                ? new RemoteWebDriver(toUrl(gridUrl.get()), options)
                : localDriver(options);
        try {
            driver.manage().timeouts()
                    .implicitlyWait(ConfigReader.getSeconds("implicitWait"))
                    .pageLoadTimeout(ConfigReader.getSeconds("pageLoadTimeout"));
            return driver;
        } catch (RuntimeException e) {
            driver.quit();
            throw e;
        }
    }

    private static Capabilities options(String browser, boolean headless) {
        return switch (browser) {
            case "chrome" -> {
                ChromeOptions options = new ChromeOptions();
                options.addArguments(WINDOW_SIZE, "--disable-notifications");
                if (headless) {
                    options.addArguments("--headless=new");
                }
                yield options;
            }
            case "edge" -> {
                EdgeOptions options = new EdgeOptions();
                options.addArguments(WINDOW_SIZE, "--disable-notifications");
                if (headless) {
                    options.addArguments("--headless=new");
                }
                yield options;
            }
            case "firefox" -> {
                FirefoxOptions options = new FirefoxOptions();
                options.addArguments("--width=" + WINDOW_WIDTH, "--height=" + WINDOW_HEIGHT);
                options.addPreference("dom.webnotifications.enabled", false);
                if (headless) {
                    options.addArguments("-headless");
                }
                yield options;
            }
            default -> throw new IllegalArgumentException(
                    "Unsupported browser '" + browser + "'. Use chrome, firefox or edge.");
        };
    }

    private static WebDriver localDriver(Capabilities options) {
        if (options instanceof ChromeOptions chrome) {
            return new ChromeDriver(chrome);
        }
        if (options instanceof EdgeOptions edge) {
            return new EdgeDriver(edge);
        }
        return new FirefoxDriver((FirefoxOptions) options);
    }

    private static URL toUrl(String gridUrl) {
        try {
            return URI.create(gridUrl).toURL();
        } catch (IllegalArgumentException | MalformedURLException e) {
            throw new IllegalStateException("gridUrl is not a valid URL: " + gridUrl, e);
        }
    }
}
