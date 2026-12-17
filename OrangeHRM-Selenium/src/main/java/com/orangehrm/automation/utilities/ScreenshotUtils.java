package com.orangehrm.automation.utilities;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Optional;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebDriverException;

/** Captures browser screenshots into the {@code screenshots} directory. */
public final class ScreenshotUtils {

    private static final Logger LOG = LogManager.getLogger(ScreenshotUtils.class);
    private static final Path DIRECTORY = Path.of("screenshots");
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    private ScreenshotUtils() {
    }

    /**
     * Saves a PNG and returns the image as Base64 for embedding in the report. Returns empty when the
     * browser cannot provide a screenshot, so that the original test failure is never masked.
     */
    public static Optional<String> capture(WebDriver driver, String name) {
        try {
            byte[] image = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Files.createDirectories(DIRECTORY);
            Path file = DIRECTORY.resolve(name.replaceAll("[^A-Za-z0-9_-]", "_")
                    + "_" + LocalDateTime.now().format(TIMESTAMP) + ".png");
            Files.write(file, image);
            LOG.info("Screenshot saved: {}", file.toAbsolutePath());
            return Optional.of(Base64.getEncoder().encodeToString(image));
        } catch (WebDriverException | IOException e) {
            LOG.error("Unable to capture screenshot for {}", name, e);
            return Optional.empty();
        }
    }
}
